package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.io.uml.UMLClassDiagramWriterException;

/**
 * Writes Unified Modelling Language (UML) Class Diagrams to a specified
 * destination.
 */
public interface UMLClassDiagramWriter {
	/**
	 * Writes the provided Unified Modelling Language (UML) Class Diagram
	 * {@link UMLClassDiagram} to the specified destination.
	 * 
	 * @param diagram The Unified Modelling Language (UML) Class Diagram
	 *                {@link UMLClassDiagram} to write to the specified destination.
	 * @throws ArgumentNullException          Thrown if diagram is null.
	 * @throws UMLClassDiagramWriterException Thrown if writing fails.
	 */
	public void write(UMLClassDiagram diagram) throws ArgumentNullException, UMLClassDiagramWriterException;
}
