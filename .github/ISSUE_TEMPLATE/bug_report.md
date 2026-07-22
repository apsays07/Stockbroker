name: Bug Report
description: File a bug report to help us improve the platform.
title: "[BUG] "
labels: ["bug"]
assignees: []
body:
  - type: markdown
    attributes:
      value: |
        Please provide details to help us reproduce and resolve this bug.
  - type: textarea
    id: description
    attributes:
      label: Description
      description: Provide a clear description of the bug.
      placeholder: Describe the unexpected behavior...
    validations:
      required: true
  - type: textarea
    id: steps
    attributes:
      label: Steps to Reproduce
      description: Explain how to reproduce the bug.
      placeholder: |
        1. Go to '...'
        2. Click on '...'
        3. Scroll down to '...'
        4. See error
    validations:
      required: true
  - type: textarea
    id: expected
    attributes:
      label: Expected Behavior
      description: Describe what should have happened.
      placeholder: What did you expect to see?
    validations:
      required: true
  - type: textarea
    id: logs
    attributes:
      label: Error Logs or Screenshots
      description: Relevant logs, stacktraces, or screenshots.
      placeholder: Paste any logs or stacktraces here...
    validations:
      required: false
