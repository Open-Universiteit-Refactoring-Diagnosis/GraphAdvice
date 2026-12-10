package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * An Implementation in a Unified Modelling Language (UML) Class Diagram.
 * 
 * @param implementingClass    The implementing class.
 * @param implementedInterface The implemented interface.
 */
public final record UMLImplementation(UMLClass implementingClass, UMLInterface implementedInterface) {
	public UMLImplementation {
		ArgumentGuard.requireNotNull(implementingClass, "implementingClass");
		ArgumentGuard.requireNotNull(implementedInterface, "implementedInterface");
	}
}
