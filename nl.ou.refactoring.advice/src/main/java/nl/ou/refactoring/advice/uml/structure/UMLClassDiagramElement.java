package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;

/**
 * Marker interface for a Unified Modelling Language (UML) Class Diagram
 * element.
 */
public abstract class UMLClassDiagramElement<T extends GraphNodeCode> {
	protected final T codeNode;
	protected final UMLClassDiagram diagram;

	/**
	 * Initialises a new instance of {@link UMLClassDiagramElement}.
	 * 
	 * @param diagram  The Unified Modelling Language (UML) diagram that owns this
	 *                 element.
	 * @param codeNode The node from the Refactoring Advice Graph (RAG) that
	 *                 represents the element.
	 * @throws ArgumentNullException Thrown if diagram or codeNode is null.
	 */
	protected UMLClassDiagramElement(UMLClassDiagram diagram, T codeNode) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(codeNode, "codeNode");
		this.diagram = diagram;
		this.codeNode = codeNode;
	}

	/**
	 * Gets the code node from the Refactoring Advice Graph (RAG) that this UML
	 * element represents.
	 * 
	 * @return A {@link GraphNodeCode} from the Refactoring Advice Graph (RAG).
	 */
	public final T getCodeNode() {
		return this.codeNode;
	}

	/**
	 * Gets the Unified Modelling Language (UML) Class Diagram that owns this
	 * element.
	 * 
	 * @return The Unified Modelling Language (UML) Class Diagram
	 *         {@link UMLClassDiagram} that owns this element.
	 */
	public final UMLClassDiagram getDiagram() {
		return this.diagram;
	}

	/**
	 * Gets the name of the Unified Modelling Language (UML) element.
	 * 
	 * @return The name of the Unified Modelling Language (UML) element.
	 */
	public abstract String getName();

	/**
	 * Gets the full name of the Unified Modelling Language (UML) element.
	 * 
	 * @return The full name of the Unified Modelling Language (UML) element.
	 */
	public abstract String getNameFull();

	@Override
	public String toString() {
		return this.getName();
	}
}