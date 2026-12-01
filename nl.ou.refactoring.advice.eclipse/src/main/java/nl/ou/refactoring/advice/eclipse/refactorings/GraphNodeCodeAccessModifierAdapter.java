package nl.ou.refactoring.advice.eclipse.refactorings;

import org.eclipse.jdt.core.Flags;
import org.eclipse.jdt.core.IMember;
import org.eclipse.jdt.core.JavaModelException;

import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;

/**
 * Adapter for determining {@link GraphNodeCodeAccessModifier} from an
 * {@link IMember}.
 */
public final class GraphNodeCodeAccessModifierAdapter {
	private GraphNodeCodeAccessModifierAdapter() {
		// NOOP
	}

	/**
	 * Gets the access modifier for the specified code member.
	 * 
	 * @param member The code member.
	 * @return The access modifier for the specified code member.
	 * @throws JavaModelException Thrown if the access flags could not be retrieved.
	 */
	public static GraphNodeCodeAccessModifier getAccessModifier(IMember member) throws JavaModelException {
		final var flags = member.getFlags();
		if (Flags.isPublic(flags)) {
			return GraphNodeCodeAccessModifier.PUBLIC;
		}
		if (Flags.isProtected(flags)) {
			return GraphNodeCodeAccessModifier.PROTECTED;
		}
		if (Flags.isPrivate(flags)) {
			return GraphNodeCodeAccessModifier.PRIVATE;
		}
		// isPackageDefault
		return GraphNodeCodeAccessModifier.PACKAGE;
	}
}
