# RAG recovery before the evaluation receipt

## Overview

The Windows probe interrupts the LangGraph coordinator after the evaluator has written its verdict and before it publishes receipt 02. It exercises ready and blocked inputs.

## Recovery evidence

The resumed coordinator reuses stage 01, preserves the unadmitted verdict bytes and retries evaluation once. A completed follow-up replay returns the sealed verdict with zero graph nodes or stage commands dispatched. The receipt binds the original Extent and JUnit identities and records admission and evaluation timings.

- [Recovery receipt](evidence/qualification.json)
- [Execution and resumption contract](../../../docs/testing/execution/ATF_QualificationExecution.md)
