# Branching Strategy

## Overview

* Our project uses a DevTask based branching workflow to ensure every code change is tracked and linked to a specific task.

## Workflow

1. Create a DevTask

    Before starting development, create a DevTask describing the work to be done.
    Example: Write unit test for business/handler

2. Create a branch from the DevTask

    Create a new branch linked to that DevTask.
    Example branch name:
    23-write-unit-test-for-business-handler

3. Implement the task

    Complete all development and commits in this branch only.

4. Open a merge request

    When finished, open a merge request to merge the branch into main.
    The merge request title should match the task, for example:
    Resolve "Write unit test for business/handler"

5. Merge after review

    After review and approval, merge the branch into main.
    This keeps the DevTask, branch, and merge history connected for tracking.

## Goal

* Ensure every change is tied to a DevTask

* Maintain clear tracking between tasks and code

* Keep the repository organized and traceable
