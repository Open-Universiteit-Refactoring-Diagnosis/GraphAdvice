package nl.ou.refactoring.advice.uml.structure;

import java.util.Collections;
import java.util.List;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A Unified Modelling Language (UML) operation.
 * 
 * @param name       The name of the UML operation.
 * @param parameters The parameters of the UML operation.
 * @param returnType The return type of the UML operation.
 */
public final record UMLOperation(String name, List<UMLOperationParameter> parameters, String returnType)
		implements UMLClassDiagramElement {
	public UMLOperation {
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
}
