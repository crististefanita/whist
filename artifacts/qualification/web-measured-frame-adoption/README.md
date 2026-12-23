# Measured Web frames and shared palette reuse

## Overview

This check covers the packaged Whist Pages worker and a browser consumer that uses the shared server with its default frame policy. The consumer keeps its own surface and borrows the Whist palette.

## Evidence

- The packaged Pages worker increased each fitted seat frame by 15 logical pixels after a 12-pixel input increase. A separate change to the action-label reserve raised the minimum board height with the seat heights intact.
- On the same restored four-seat match in Edge, the default consumer rendered identical board, hand and seat geometry after applying the full Whist palette. The paint color changed. The default consumer kept 55-pixel seat frames under measurement inputs that produced 127-pixel frames in the explicit opt-in control.
- The normal adapter test and Pages contract passed. The receipt pins the site, shared renderer and three original screenshots.

- [Qualification receipt](evidence/qualification.json)
- [Browser presentation](../../../docs/platform/ATF_BrowserPresentation.md)
