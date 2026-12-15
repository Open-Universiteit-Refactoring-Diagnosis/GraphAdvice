package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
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
public final record UMLInterface(UMLClassDiagram diagram, GraphNodeInterface interfaceNode, String name,
		Collection<UMLOperation> operations) implements UMLClassDiagramElement {
	public UMLInterface {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(interfaceNode, "interfaceNode");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (operations == null) {
			operations = Collections.unmodifiableList(List.of());
		} else if (operations instanceof List<UMLOperation>) {
			operations = Collections.unmodifiableList((List<UMLOperation>) operations);
		} else {
			operations = operations.stream().collect(Collectors.toUnmodifiableList());
		}
	}

	@Override
	public GraphNodeCode getCodeNode() {
		return this.interfaceNode();
	}

	@Override
	public UMLClassDiagram getDiagram() {
		return this.diagram();
	}
	
	@Override
	public final String toString() {
		return this.interfaceNode.getInterfaceName();
	}
}
