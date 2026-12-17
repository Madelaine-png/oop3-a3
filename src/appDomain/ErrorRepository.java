package appDomain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.regex.Pattern;

import implementations.BSTree;

/**
 * Stores the error codes found in processed log files. Each unique code is
 * kept once in a BSTree, and its occurrences are kept in a map keyed by the
 * code. The repository is saved between runs with serialization.
 */
public class ErrorRepository implements Serializable
{
	private static final long serialVersionUID = 1L;

	/** Default repository file name. */
	public static final String DEFAULT_REPOSITORY_FILE = "repository.ser";

	private static final Pattern ERROR_CODE = Pattern.compile( "[A-Za-z]+-\\d{4}" );

	private BSTree tree;
	private HashMap<String, ArrayList<ErrorLocation>> locations;

	/**
	 * Creates an empty repository.
	 */
	public ErrorRepository()
	{
		tree = new BSTree();
		locations = new HashMap<String, ArrayList<ErrorLocation>>();
	}

	/**
	 * Restores a repository from a file. Returns an empty repository if the
	 * file does not exist, or prints a warning and returns an empty one if it
	 * cannot be read.
	 *
	 * @param path the repository file path
	 * @return the restored repository, or an empty one
	 */
	public static ErrorRepository load( String path )
	{
		File file = new File( path );
		if ( !file.exists() )
		{
			return new ErrorRepository();
		}

		try ( ObjectInputStream in = new ObjectInputStream( new FileInputStream( file ) ) )
		{
			Object obj = in.readObject();
			if ( obj instanceof ErrorRepository )
			{
				return ( ErrorRepository ) obj;
			}
			System.err.println( "Warning: " + path + " does not contain a tracker repository. Starting a new one." );
		}
		catch ( InvalidClassException e )
		{
			System.err.println( "Warning: " + path + " was saved by an incompatible version of the program. Starting a new repository." );
		}
		catch ( ClassNotFoundException e )
		{
			System.err.println( "Warning: " + path + " contains unknown data. Starting a new repository." );
		}
		catch ( IOException e )
		{
			System.err.println( "Warning: could not read " + path + " (" + e.getMessage() + "). Starting a new repository." );
		}
		return new ErrorRepository();
	}

	/**
	 * Saves this repository to a file, replacing any existing file.
	 *
	 * @param path the repository file path
	 * @throws IOException if the file cannot be written
	 */
	public void save( String path ) throws IOException
	{
		try ( ObjectOutputStream out = new ObjectOutputStream( new FileOutputStream( path ) ) )
		{
			out.writeObject( this );
		}
	}

	/**
	 * Reads a log file line by line and records the error code at the start
	 * of each line. Blank lines and lines without a valid code are skipped.
	 *
	 * @param path the log file path
	 * @return the number of error codes recorded
	 * @throws FileNotFoundException if the file does not exist
	 * @throws IOException           if the file cannot be read
	 */
	public int processFile( String path ) throws FileNotFoundException, IOException
	{
		File file = new File( path );
		if ( !file.isFile() )
		{
			throw new FileNotFoundException( "Input file not found: " + path );
		}

		String fileName = file.getName();
		int lineNumber = 0;
		int recorded = 0;

		try ( BufferedReader reader = new BufferedReader( new FileReader( file ) ) )
		{
			String line;
			while ( ( line = reader.readLine() ) != null )
			{
				lineNumber++;
				String code = extractCode( line );
				if ( code != null )
				{
					addOccurrence( code, fileName, lineNumber );
					recorded++;
				}
			}
		}
		return recorded;
	}

	/**
	 * Returns the error code at the start of a line.
	 *
	 * @param line a line from a log file
	 * @return the error code, or null if the line has none
	 */
	private String extractCode( String line )
	{
		String trimmed = line.trim();
		if ( trimmed.isEmpty() )
		{
			return null;
		}
		String firstWord = trimmed.split( "\\s+", 2 )[0];
		if ( ERROR_CODE.matcher( firstWord ).matches() )
		{
			return firstWord;
		}
		return null;
	}

	/**
	 * Records one occurrence of a code, adding the code to the tree if new.
	 *
	 * @param code       the error code
	 * @param fileName   the log file name
	 * @param lineNumber the line number
	 */
	private void addOccurrence( String code, String fileName, int lineNumber )
	{
		tree.add( code );
		ArrayList<ErrorLocation> list = locations.get( code );
		if ( list == null )
		{
			list = new ArrayList<ErrorLocation>();
			locations.put( code, list );
		}
		// skip it if this exact file and line was already recorded
		// (happens when the same log file is processed again)
		for ( ErrorLocation existing : list )
		{
			if ( existing.getFileName().equals( fileName ) && existing.getLineNumber() == lineNumber )
			{
				return;
			}
		}
		list.add( new ErrorLocation( fileName, lineNumber ) );
	}

	/**
	 * Returns the tree of unique error codes.
	 *
	 * @return the tree
	 */
	public BSTree getTree()
	{
		return tree;
	}

	/**
	 * Returns a copy of every occurrence of a code.
	 *
	 * @param code the error code
	 * @return the occurrences; empty if the code was never recorded
	 */
	public ArrayList<ErrorLocation> getLocations( String code )
	{
		ArrayList<ErrorLocation> list = locations.get( code );
		if ( list == null )
		{
			return new ArrayList<ErrorLocation>();
		}
		return new ArrayList<ErrorLocation>( list );
	}

	/**
	 * Returns the files a code occurs in, each listed once.
	 *
	 * @param code the error code
	 * @return the unique file names; empty if the code was never recorded
	 */
	public ArrayList<String> getFileNames( String code )
	{
		LinkedHashSet<String> names = new LinkedHashSet<String>();
		for ( ErrorLocation location : getLocations( code ) )
		{
			names.add( location.getFileName() );
		}
		return new ArrayList<String>( names );
	}

	/**
	 * Returns how many times a code has occurred across all files.
	 *
	 * @param code the error code
	 * @return the number of occurrences; 0 if never recorded
	 */
	public int getFrequency( String code )
	{
		ArrayList<ErrorLocation> list = locations.get( code );
		return list == null ? 0 : list.size();
	}
}
