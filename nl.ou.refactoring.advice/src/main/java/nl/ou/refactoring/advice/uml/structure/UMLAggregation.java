package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * An aggregation in a Unified Modelling Language (UML) Class Diagram.
 * 
 * @param aggregator  The aggregator.
 * @param aggregation The aggregation.
 */
public final record UMLAggregation(UMLClass aggregator, UMLClass aggregation) {
	public UMLAggregation {
		ArgumentGuard.requireNotNull(aggregator, "aggregator");
		ArgumentGuard.requireNotNull(aggregation, "aggregation");
	}
}
