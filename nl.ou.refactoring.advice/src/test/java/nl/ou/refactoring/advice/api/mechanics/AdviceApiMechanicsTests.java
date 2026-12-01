package nl.ou.refactoring.advice.api.mechanics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

final class AdviceApiMechanicsTests {
	@ParameterizedTest
	@ArgumentsSource(AdviceApiMechanicsGetMicrostepSingleTestArgumentsProvider.class)
	@DisplayName("Should get a single microstep in a Refactoring Advice Graph (RAG)")
	public void getMicrostepSingleTests(Runnable testExecutor) {
		testExecutor.run();
	}
}
