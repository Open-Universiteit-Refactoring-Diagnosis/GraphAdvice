package nl.ou.refactoring.advice.eclipse.refactorings.methods;

import java.util.ArrayList;
import java.util.function.BiConsumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.code.AdviceApiCode;
import nl.ou.refactoring.advice.api.mechanics.AdviceApiMechanics;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationMove;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.eclipse.refactorings.GraphChangedEvent;
import nl.ou.refactoring.advice.eclipse.refactorings.GraphNodeCodeAccessModifierAdapter;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringInputsComposite;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

/**
 * A composite for inputs of a Pull Up Method refactoring.
 */
public final class PullUpMethodInputsComposite extends RefactoringInputsComposite<GraphOperationMove> {
	private class PopulateRunnable implements Runnable {
		private final PullUpMethodInputsComposite composite;
		private final IMethod selectedMethod;

		/**
		 * Initialises a new instance of {@link PopulateRunnable}.
		 * 
		 * @param selectedMethod
		 * @param composite
		 */
		public PopulateRunnable(final IMethod selectedMethod, final PullUpMethodInputsComposite composite) {
			this.selectedMethod = selectedMethod;
			this.composite = composite;
		}

		@Override
		public void run() {
			try {
				LOGGER.trace("Finding superclass of method's declaring class");
				final var selectedMethodDeclaringClass = selectedMethod.getDeclaringType();
				final var selectedMethodDeclaringClassHierarchy =
						selectedMethodDeclaringClass.newSupertypeHierarchy(new NullProgressMonitor());
				final var superClass =
						selectedMethodDeclaringClassHierarchy.getSuperclass(selectedMethodDeclaringClass);
				final var superClassFQName = superClass.getFullyQualifiedName();
				this.composite.targetClassValueLabelWidget.setText(superClassFQName);

				LOGGER.trace("Hydrating Refactoring Advice Graph (RAG)");
				final var graph = this.composite.getGraph();
				final var graphClone = graph.clone(graph.getRefactoringName());

				// Selected method
				final var selectedMethodDeclaringClassFQName = selectedMethodDeclaringClass.getFullyQualifiedName();
				final var selectedMethodName = selectedMethod.getElementName();
				final var selectedMethodAccessModifier =
						GraphNodeCodeAccessModifierAdapter.getAccessModifier(selectedMethod);
				final var operationNodeSelected =
						AdviceApiCode.computeMethodSpecification(
								graphClone,
								selectedMethodDeclaringClassFQName,
								selectedMethodName,
								new ArrayList<>(), // TODO method arguments
								selectedMethodAccessModifier);

				// Target class
				final var targetClassFQName = superClass.getFullyQualifiedName();
				final var classNodeTarget =
						graphClone.getNode(targetClassFQName, GraphNodeClass.class)
								.orElseThrow(
										() -> new RuntimeException(
												"Could not find class node '" + targetClassFQName + "'"));

				// Get microstep nodes and associate them with the appropriate Code Context
				// nodes.
				final var microstepAddMethod =
						AdviceApiMechanics.getMicrostepSingle(graphClone, GraphNodeMicrostepAddMethod.class);
				final var operationNodeMoved = operationNodeSelected.clone(graphClone);
				microstepAddMethod.adds(operationNodeMoved);
				classNodeTarget.has(operationNodeMoved);
				final var microstepRemoveMethod =
						AdviceApiMechanics.getMicrostepSingle(graphClone, GraphNodeMicrostepRemoveMethod.class);
				microstepRemoveMethod.removes(operationNodeSelected);

				// Get advice from ReFRA.
				/*
				 * final var refraAdvisorService = Activator.getAdvisorService();
				 * refraAdvisorService.register((advisor) -> { advisor.addAdvisorListener(new
				 * AdvisorListener() {
				 * 
				 * @Override public void onDangersChanged(List<Danger> dangers) { for (final var
				 * danger : dangers) { LOGGER.debug("Danger: {}", danger.toString());
				 * advisor.adviseDanger(danger); } } }); }); final var refraRefactoringFactory =
				 * new RefactoringFactory(); final var refdMethodProgramLocation = new
				 * ProgramLocation(); final var refdMethodSpecification = new
				 * MethodSpecification(refdMethodProgramLocation); final var
				 * refdClassProgramLocation = new ProgramLocation(); final var
				 * refdClassSpecification = new ClassSpecification(refdClassProgramLocation);
				 * final var refraPullUpMethodRefactoringConfig = new
				 * PullUpMethodConfig(refdMethodSpecification, refdClassSpecification); final
				 * var refraPullUpMethodRefactoring =
				 * refraRefactoringFactory.createRefactoring(null);
				 * refraAdvisorService.start(refraPullUpMethodRefactoring,
				 * selectedMethod.getJavaProject().getProject());
				 */

				this.composite.targetClassValueLabelWidget.redraw();
				this.composite.onGraphChanged(new GraphChangedEvent(graphClone));
			} catch (Exception ex) {
				ex.printStackTrace();
				LOGGER.error("Failed to populate super class of selected method's declaring class");
			}
		}
	}

	private static final Logger LOGGER = LogManager.getLogger(PullUpMethodInputsComposite.class);
	private final Label selectedMethodDeclaringClassNameLabelWidget;
	private final Label selectedMethodDeclaringClassValueLabelWidget;
	private final Label selectedMethodNameLabelWidget;
	private final Label selectedMethodNameValueLabelWidget;
	private final Label targetClassLabelWidget;
	private final Label targetClassValueLabelWidget;

	/**
	 * Initialises a new instance of {@link PullUpMethodInputsComposite}.
	 * 
	 * @param parent              The parent composite.
	 * @param selectedMethod      The method selected to pull up.
	 * @param graph               The Refactoring Advice Graph (RAG).
	 * @param dangersDelegate     A delegate method that inserts relevant danger
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts relevant resolution
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if parent, selectedMethod or graph is
	 *                               null.
	 */
	public PullUpMethodInputsComposite(
			final Composite parent,
			final IMethod selectedMethod,
			final Graph graph,
			final BiConsumer<Graph, GraphOperationMove> dangersDelegate,
			final BiConsumer<Graph, GraphOperationMove> resolutionsDelegate) throws ArgumentNullException {
		super(parent, graph, dangersDelegate, resolutionsDelegate);
		ArgumentGuard.requireNotNull(selectedMethod, "selectedMethod");

		final var selectedMethodName = selectedMethod.getElementName();
		final var selectedMethodDeclaringClass = selectedMethod.getDeclaringType();
		final var selectedMethodDeclaringClassFQName = selectedMethodDeclaringClass.getFullyQualifiedName();

		final var gridLayout = new GridLayout(2, false);
		gridLayout.marginWidth = 5;
		gridLayout.marginHeight = 5;
		this.setLayout(gridLayout);

		// Selected Method
		this.selectedMethodNameLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodNameLabelWidget.setText("Method to pull up:");

		this.selectedMethodNameValueLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodNameValueLabelWidget.setText(selectedMethodName);

		// Source Class
		this.selectedMethodDeclaringClassNameLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodDeclaringClassNameLabelWidget.setText("Origin Class:");

		this.selectedMethodDeclaringClassValueLabelWidget = new Label(this, SWT.NONE);
		this.selectedMethodDeclaringClassValueLabelWidget.setText(selectedMethodDeclaringClassFQName);

		// Target Class
		this.targetClassLabelWidget = new Label(this, SWT.NONE);
		this.targetClassLabelWidget.setText("Class to pull method up to:");

		this.targetClassValueLabelWidget = new Label(this, SWT.NONE);
		this.getDisplay().asyncExec(new PopulateRunnable(selectedMethod, this));
	}
}
