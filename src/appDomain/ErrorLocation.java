package appDomain;

import java.io.Serializable;

/**
 * One occurrence of an error code: the log file it was found in and its line
 * number.
 */
public class ErrorLocation implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final String fileName;
	private final int lineNumber;

	/**
	 * Creates a location for an error code occurrence.
	 *
	 * @param fileName   the log file name
	 * @param lineNumber the line number, starting at 1
	 * @throws IllegalArgumentException if fileName is null or lineNumber is
	 *                                  less than 1
	 */
	public ErrorLocation( String fileName, int lineNumber ) throws IllegalArgumentException
	{
		if ( fileName == null )
		{
			throw new IllegalArgumentException( "File name must not be null." );
		}
		if ( lineNumber < 1 )
		{
			throw new IllegalArgumentException( "Line number must be 1 or greater." );
		}
		this.fileName = fileName;
		this.lineNumber = lineNumber;
	}

	/**
	 * Returns the log file name.
	 *
	 * @return the file name
	 */
	public String getFileName()
	{
		return fileName;
	}

	/**
	 * Returns the line number within the log file.
	 *
	 * @return the line number
	 */
	public int getLineNumber()
	{
		return lineNumber;
	}

	/**
	 * Returns this location as fileName:lineNumber.
	 *
	 * @return the location as text
	 */
	@Override
	public String toString()
	{
		return fileName + ":" + lineNumber;
	}
}
