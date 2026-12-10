package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * An Inheritance (Generalisation) in a Unified Modelling Language (UML) Class
 * Diagram.
 * 
 * @param parent The parent class.
 * @param child  The child class.
 */
public final record UMLInheritance(UMLClass parent, UMLClass child) {
	public UMLInheritance {
		ArgumentGuard.requireNotNull(parent, "parent");
		ArgumentGuard.requireNotNull(child, "child");
	}
}
