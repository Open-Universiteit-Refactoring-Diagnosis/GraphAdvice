package nl.ou.refactoring.advice.uml.structure;

/**
 * The visibility of a UML class member.
 */
public enum UMLVisibility {
	/**
	 * A public member. ( + )
	 */
	PUBLIC,

	/**
	 * A private member. ( - )
	 */
	PRIVATE,

	/**
	 * A protected member. ( # )
	 */
	PROTECTED,

	/**
	 * A package member. ( ~ )
	 */
	PACKAGE,
}
