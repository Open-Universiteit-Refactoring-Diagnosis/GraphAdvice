package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;

/**
 * Marker interface for a Unified Modelling Language (UML) Class Diagram
 * element.
 */
public interface UMLClassDiagramElement {
	/**
	 * Gets the code node from the Refactoring Advice Graph (RAG) that this UML
	 * element represents.
	 * 
	 * @return A {@link GraphNodeCode} from the Refactoring Advice Graph (RAG).
	 */
	public GraphNodeCode getCodeNode();

	/**
	 * Gets the Unified Modelling Language (UML) Class Diagram that owns this
	 * element.
	 * 
	 * @return The Unified Modelling Language (UML) Class Diagram
	 *         {@link UMLClassDiagram} that owns this element.
	 */
	public UMLClassDiagram getDiagram();
}