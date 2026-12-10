package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * An Association in a Unified Modelling Language (UML) Class Diagram.
 * 
 * @param left  The left member of the association.
 * @param right The right member of the association.
 */
public final record UMLAssociation(UMLClass left, UMLClass right) {
	public UMLAssociation {
		ArgumentGuard.requireNotNull(left, "left");
		ArgumentGuard.requireNotNull(right, "right");
	}
}
