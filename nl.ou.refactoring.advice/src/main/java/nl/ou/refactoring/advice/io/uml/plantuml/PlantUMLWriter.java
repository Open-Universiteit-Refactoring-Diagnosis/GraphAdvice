package nl.ou.refactoring.advice.io.uml.plantuml;

import java.io.PrintWriter;
import java.io.StringWriter;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;

/**
 * Abstract implementation of a writer that writes a PlantUML specification.
 */
public abstract class PlantUMLWriter implements AutoCloseable {
	/**
	 * Indicates the end of a Unified Modelling Language (UML) specification in
	 * PlantUML.
	 */
	private static final String END_UML = "@enduml";

	/**
	 * The content of an indent at the start of a line in the PlantUML
	 * specification.
	 */
	private static final String INDENT = "  ";

	/**
	 * Indicates the start of a Unified Modelling Language (UML) specification in
	 * PlantUML.
	 */
	private static final String START_UML = "@startuml";

	/**
	 * The index of the indent that multiplies the indent level.
	 */
	private int indentIndex = 0;

	/**
	 * Writes PlantUML specification to an output provided in the constructor.
	 */
	private final PrintWriter printWriter;

	/**
	 * Initialises a new instance of {@link PlantUMLWriter}.
	 * 
	 * @param stringWriter Writes the PlantUML specification.
	 * @throws ArgumentNullException Thrown if stringWriter is null.
	 */
	public PlantUMLWriter(StringWriter stringWriter) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(stringWriter, "stringWriter");
		this.printWriter = new PrintWriter(stringWriter);
	}

	@Override
	public void close() {
		this.printWriter.flush();
		this.printWriter.close();
	}

	/**
	 * Gets the current indent index.
	 * 
	 * @return The current indent index.
	 */
	protected int getIndentIndex() {
		return indentIndex;
	}

	/**
	 * Decreases the indent and returns the decremented indent index. The decrement
	 * stops at floor 0 and then keeps setting and returning 0.
	 * 
	 * @return The decremented indent index with floor 0.
	 */
	protected int indentDecrease() {
		return (this.indentIndex = Math.max(0, this.indentIndex - 1));
	}

	/**
	 * Increases the indent and returns the incremented indent index;
	 * 
	 * @return The incremented indent index.
	 */
	protected int indentIncrease() {
		return (this.indentIndex += 1);
	}

	/**
	 * Prints the provided text to the PlantUML output.
	 * 
	 * @param text The text to print to the PlantUML output.
	 */
	protected final void print(String text) {
		this.printWriter.print(text);
	}

	/**
	 * Prints a new line with the provided text to the PlantUML output.
	 * 
	 * @param text The text in the new line to print to the PlantUML output.
	 */
	protected final void printLine(String text) {
		this.printWriter.println(INDENT.repeat(indentIndex) + text);
	}

	/**
	 * Prints the "enduml" directive of a PlantUML diagram.
	 */
	protected final void writeEndUml() {
		this.printLine(END_UML);
	}

	/**
	 * Prints a "set separator" directive for a PlantUML diagram. This is the
	 * delimiter used for automatic package creation in class (and related)
	 * diagrams.
	 * 
	 * @param separator The delimiter of packages.
	 */
	protected final void writeSetSeparator(String separator) {
		this.printLine(String.format("set separator %s", separator));
	}

	/**
	 * Prints the "startuml" directive of a PlantUML diagram.
	 * 
	 * @param diagramName The name of the diagram.
	 */
	protected final void writeStartUml(String diagramName) {
		this.printLine(String.format("%s %s", START_UML, diagramName));
	}
}
