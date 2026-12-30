package nl.ou.refactoring.advice.uml.structure;

import java.util.List;

import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeInterface;

/**
 * A Unified Modelling Language (UML) interface.
 * 
 * @param diagram       The Unified Modelling Language (UML) Class Diagram that
 *                      owns this interface element.
 * @param interfaceNode The interface node from the Refactoring Advice Graph
 *                      (RAG).
 * @param name          The name of the interface.
 * @param operations    The operations in the interface.
 */
public final class UMLInterface extends UMLClassDiagramElement<GraphNodeInterface> {
	private final List<UMLOperation> operations;

	/**
	 * Initialises a new instance of {@link UMLInterface}.
	 * 
	 * @param diagram       The Unified Modelling Language (UML) class diagram that
	 *                      owns this interface.
	 * @param interfaceNode The node from the Refactoring Advice Graph (RAG) that
	 *                      represents the interface.
	 * @throws ArgumentNullException Thrown if diagram or interfaceNode is null.
	 */
	public UMLInterface(UMLClassDiagram diagram, GraphNodeInterface interfaceNode) throws ArgumentNullException {
		super(diagram, interfaceNode);
		// TODO extract operations
		this.operations = List.of();
	}

	/**
	 * Gets the operations defined by this interface.
	 * 
	 * @return The operations defined by this interface.
	 */
	public List<UMLOperation> getOperations() {
		return this.operations;
	}

	@Override
	public String getName() {
		return this.codeNode.getInterfaceName();
	}

	@Override
	public String getNameFull() {
		final var stringBuilder = new StringBuilder();
		// TODO package name
		stringBuilder.append(this.codeNode.getInterfaceName());
		return stringBuilder.toString();
	}
}
