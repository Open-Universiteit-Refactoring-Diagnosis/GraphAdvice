package nl.ou.refactoring.advice.io.uml;

/**
 * An exception that is thrown by the {@link UMLClassDiagramWriter} if writing
 * fails.
 */
public abstract class UMLClassDiagramWriterException extends RuntimeException {
	/**
	 * A generated serial version unique identifier for serialisation purposes.
	 */
	private static final long serialVersionUID = -220901274371787442L;

	/**
	 * Initialises a new instance of {@link UMLClassDiagramWriterException}.
	 */
	protected UMLClassDiagramWriterException() {
	}
}
