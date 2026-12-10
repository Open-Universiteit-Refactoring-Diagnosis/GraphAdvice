package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A One Way Association in a Unified Modelling Language (UML) Class Diagram.
 */
public final record UMLAssociationOneWay(UMLClass origin, UMLClass destination) {
	public UMLAssociationOneWay {
		ArgumentGuard.requireNotNull(origin, "origin");
		ArgumentGuard.requireNotNull(destination, "destination");
	}
}
