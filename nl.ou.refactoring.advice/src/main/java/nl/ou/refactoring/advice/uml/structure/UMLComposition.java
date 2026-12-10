package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A composition in a Unified Modelling Language (UML) Class Diagram.
 * 
 * @param composer  The composer.
 * @param component The component.
 */
public final record UMLComposition(UMLClass composer, UMLClass component) {
	public UMLComposition {
		ArgumentGuard.requireNotNull(composer, "composer");
		ArgumentGuard.requireNotNull(component, "component");
	}
}
