# Stopping AutoGame while a decision is queued

## Overview

The Whist Android component probe stops AutoGame after the worker calculates a human-seat bid or card and before the owner processes the delivery. It checks the active header action, the saved session and the accepted command trace.

## Evidence

The controlled owner drains the response after stopping in four bidding and play cases across English and Romanian. Restarting AutoGame on the same turn accepts one fresh decision. The Gradle Display collection reconciled all 111 JUnit and HTML identities.

- [Qualification receipt](evidence/qualification.json)
- [Whist Android AutoGame contract](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md#autogame-for-active-hand)
