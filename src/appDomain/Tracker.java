package appDomain;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import utilities.Iterator;

/**
 * Command-line application that tracks error codes across log files. Each run
 * restores the repository, adds the error codes from one log file, saves the
 * repository and prints a report.
 * <p>
 * Usage: {@code java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]}
 * </p>
 */
public class Tracker
{
	private static final String USAGE = "Usage: java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]";

	/**
	 * Runs the tracker with the given command-line arguments.
	 *
	 * @param args the input file, a report option (-pf, -pl or -po) and an
	 *             optional -f output file
	 */
	public static void main( String[] args )
	{
		if ( args.length < 2 || args.length > 3 )
		{
			exitWithError( "Wrong number of arguments." );
		}

		String inputPath = args[0];
		String option = args[1].toLowerCase();
		if ( !option.equals( "-pf" ) && !option.equals( "-pl" ) && !option.equals( "-po" ) )
		{
			exitWithError( "Unknown option \"" + args[1] + "\". Use -pf, -pl or -po." );
		}

		String outputPath = null;
		if ( args.length == 3 )
		{
			if ( !args[2].toLowerCase().startsWith( "-f" ) || args[2].length() <= 2 )
			{
				exitWithError( "The output option must be -f followed by a file name, for example -freport.txt." );
			}
			outputPath = args[2].substring( 2 );
		}

		ErrorRepository repo = ErrorRepository.load( ErrorRepository.DEFAULT_REPOSITORY_FILE );

		try
		{
			repo.processFile( inputPath );
		}
		catch ( FileNotFoundException e )
		{
			exitWithError( e.getMessage() );
		}
		catch ( IOException e )
		{
			exitWithError( "Could not read " + inputPath + ": " + e.getMessage() );
		}

		try
		{
			repo.save( ErrorRepository.DEFAULT_REPOSITORY_FILE );
		}
		catch ( IOException e )
		{
			System.err.println( "Warning: could not save " + ErrorRepository.DEFAULT_REPOSITORY_FILE + ": " + e.getMessage() );
		}

		if ( outputPath == null )
		{
			printReport( repo, option, System.out );
		}
		else
		{
			try ( PrintStream out = new PrintStream( outputPath ) )
			{
				printReport( repo, option, out );
			}
			catch ( FileNotFoundException e )
			{
				exitWithError( "Could not write to output file " + outputPath + "." );
			}
			System.out.println( "Report written to " + outputPath );
		}
	}

	/**
	 * Prints the report for the chosen option: -pf in-order with file names,
	 * -pl pre-order with file names and line numbers, or -po post-order with
	 * file names, line numbers and frequency.
	 *
	 * @param repo   the repository to report on
	 * @param option the report option (-pf, -pl or -po)
	 * @param out    where to print the report
	 */
	private static void printReport( ErrorRepository repo, String option, PrintStream out )
	{
		if ( repo.getTree().isEmpty() )
		{
			out.println( "No error codes recorded." );
			return;
		}

		Iterator it;
		if ( option.equals( "-pf" ) )
		{
			it = repo.getTree().inorderIterator();
		}
		else if ( option.equals( "-pl" ) )
		{
			it = repo.getTree().preorderIterator();
		}
		else
		{
			it = repo.getTree().postorderIterator();
		}

		while ( it.hasNext() )
		{
			String code = it.next();
			if ( option.equals( "-pf" ) )
			{
				out.println( code + " -> " + repo.getFileNames( code ) );
			}
			else if ( option.equals( "-pl" ) )
			{
				out.println( code + " -> " + formatLocations( repo.getLocations( code ) ) );
			}
			else
			{
				out.println( code + " -> " + formatLocations( repo.getLocations( code ) )
						+ " (Frequency: " + repo.getFrequency( code ) + ")" );
			}
		}
	}

	/**
	 * Formats locations grouped by file, for example
	 * [log1.txt: 2, 10] [one.txt: 1].
	 *
	 * @param locations the locations of one error code
	 * @return the locations as text
	 */
	private static String formatLocations( ArrayList<ErrorLocation> locations )
	{
		// file name -> its line numbers, e.g. "log1.txt" -> "2, 10"
		LinkedHashMap<String, String> byFile = new LinkedHashMap<String, String>();
		for ( ErrorLocation location : locations )
		{
			String name = location.getFileName();
			if ( byFile.containsKey( name ) )
			{
				byFile.put( name, byFile.get( name ) + ", " + location.getLineNumber() );
			}
			else
			{
				byFile.put( name, "" + location.getLineNumber() );
			}
		}

		String result = "";
		for ( String name : byFile.keySet() )
		{
			if ( !result.isEmpty() )
			{
				result += " ";
			}
			result += "[" + name + ": " + byFile.get( name ) + "]";
		}
		return result;
	}

	/**
	 * Prints an error message and the usage line, then exits.
	 *
	 * @param message the error message
	 */
	private static void exitWithError( String message )
	{
		System.err.println( "Error: " + message );
		System.err.println( USAGE );
		System.exit( 1 );
	}
}
