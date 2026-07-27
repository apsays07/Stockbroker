name: Feature Request
description: Propose a new feature or improvement for the platform.
title: "[FEATURE] "
labels: ["enhancement"]
assignees: []
body:
  - type: textarea
    id: details
    attributes:
      label: Describe the Feature Idea
      description: Explain the feature you would like.
      placeholder: Describe the problem that this feature solves...
    validations:
      required: true
  - type: textarea
    id: benefit
    attributes:
      label: Expected Benefit
      description: Explain how this feature will benefit the users or developers.
      placeholder: What are the benefits of this enhancement?
    validations:
      required: true
  - type: textarea
    id: alternatives
    attributes:
      label: Alternative Solutions Considered
      description: Any alternative ideas you have explored.
      placeholder: Did you consider any other ways to solve this?
    validations:
      required: false
