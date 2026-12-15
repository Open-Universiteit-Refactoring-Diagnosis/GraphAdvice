package nl.ou.refactoring.advice.uml.structure;

import java.util.Collections;
import java.util.List;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

/**
 * A Unified Modelling Language (UML) operation.
 * 
 * @param diagram       The Unified Modelling Language (UML) Class Diagram that
 *                      owns this operation element. Cannot be null.
 * @param operationNode The operation node from the Refactoring Advice Graph
 *                      (RAG). Cannot be null.
 * @param name          The name of the UML operation. Cannot be null, an empty
 *                      string, or a string that contains only white spaces.
 * @param parameters    The parameters of the UML operation. If null, defaults
 *                      to an empty list.
 * @param returnType    The return type of the UML operation. If null, defaults
 *                      to an empty string.
 */
public final record UMLOperation(UMLClassDiagram diagram, GraphNodeOperation operationNode, String name,
		List<UMLOperationParameter> parameters, String returnType) implements UMLClassDiagramElement {
	public UMLOperation {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(operationNode, "operationNode");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (parameters == null) {
			parameters = Collections.unmodifiableList(List.of());
		} else {
			parameters = Collections.unmodifiableList(parameters);
		}
		if (returnType == null) {
			returnType = "";
		}
	}

	@Override
	public GraphNodeCode getCodeNode() {
		return this.operationNode();
	}

	@Override
	public UMLClassDiagram getDiagram() {
		return this.diagram();
	}
	
	@Override
	public final String toString() {
		return this.operationNode.getOperationName();
	}
}
