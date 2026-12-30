package nl.ou.refactoring.advice.io.uml;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.uml.structure.UMLPackage;

/**
 * A path in a package tree of a Unified Modelling Language (UML) class diagram.
 * 
 * @param umlPackage The Unified Modelling Language (UML) package. Cannot be
 *                   null.
 * @param path       The path (Qualified Name) of the package. Cannot be null,
 *                   an empty string or contain only white spaces.
 */
public final record UMLPackagePath(UMLPackage umlPackage, String path) {
	public UMLPackagePath {
		ArgumentGuard.requireNotNull(umlPackage, "umlPackage");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(path, "path");
	}

	@Override
	public final String toString() {
		return this.path;
	}
}
