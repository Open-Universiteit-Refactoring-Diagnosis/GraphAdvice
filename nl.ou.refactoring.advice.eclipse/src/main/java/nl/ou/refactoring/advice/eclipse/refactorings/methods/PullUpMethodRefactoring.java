package nl.ou.refactoring.advice.eclipse.refactorings.methods;

import java.util.function.BiConsumer;

import org.eclipse.jdt.core.IMethod;
import org.eclipse.swt.widgets.Composite;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.GraphTemplates;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationMove;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.eclipse.refactorings.Refactoring;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringInputsComposite;
import nl.ou.refactoring.advice.io.GraphReaderException;

/**
 * Represents a Pull Up Method refactoring.
 */
public final class PullUpMethodRefactoring extends Refactoring<GraphOperationMove> {
	/**
	 * Initialises a new instance of {@link PullUpMethodRefactoring}.
	 * 
	 * @param selectedMethod      The method to pull up.
	 * @param dangersDelegate     A delegate method that inserts the relevant danger
	 *                            nodes in the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts the relevant
	 *                            resolution nodes in the Refactoring Advice Graph
	 *                            (RAG).
	 * @throws ArgumentNullException Thrown if selectedMethod, dangersDelegate or
	 *                               resolutionsDelegate is null.
	 * @throws GraphReaderException  Thrown if the refactoring template could not be
	 *                               loaded.
	 */
	public PullUpMethodRefactoring(
			final IMethod selectedMethod,
			final BiConsumer<Graph, GraphOperationMove> dangersDelegate,
			final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate)
			throws ArgumentNullException, GraphReaderException {
		super(GraphTemplates.pullUpMethod(), selectedMethod, dangersDelegate, resolutionsDelegate);
	}

	@Override
	public RefactoringInputsComposite<GraphOperationMove> createComposite(Composite parent)
			throws ArgumentNullException {
		ArgumentGuard.requireNotNull(parent, "parent");
		return new PullUpMethodInputsComposite(
				parent,
				(IMethod) this.getSelectedElement(),
				this.getGraph(),
				this.dangersDelegate,
				this.resolutionsDelegate);
	}
}