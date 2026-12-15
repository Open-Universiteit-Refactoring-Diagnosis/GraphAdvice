package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A parameter in a Unified Modelling Language (UML) operation.
 * 
 * @param name     The name of the parameter.
 * @param typeName The name of the parameter data type.
 */
public final record UMLOperationParameter(String name, String typeName) {
	public UMLOperationParameter {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (typeName == null) {
			typeName = "";
		}
	}
	
	@Override
	public final String toString() {
		return this.name;
	}
}
