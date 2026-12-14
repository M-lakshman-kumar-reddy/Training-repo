# Day 01 - Git and GitHub Collaboration

## Trainee Details

- Name: Lakshman Kumar Reddy
- Date: 14-12-2026
- Training: Backend Engineering
- Branch: day-1
- Status: In Progress

## Training Objectives

- Understand Git local and remote repositories.
- Understand staging and commits.
- Learn branching strategies.
- Understand merging and merge conflicts.
- Learn Pull Request lifecycle.
- Understand .gitignore.
- Understand merge vs rebase.

## Practical Tasks

- [x] Created public training repository.
- [x] Cloned repository into VS Code.
- [x] Created day-1 branch.
- [x] Switched to day-1 branch.
- [x] Pushed branch to GitHub.
- [x] Created Day01 folder and README.md.
- [x] Created GitHub issue.
- [x] Understood local and remote repositories.
- [x] Practiced staging and commits.
- [x] Practiced branching strategy.
- [x] Configured and tested .gitignore.
- [x] Created deliberate merge conflict.
- [x] Resolved merge conflict.
- [x] Committed and pushed merge resolution.
- [ ] Understand merge vs rebase.
- [ ] Complete rebase practical.
- [ ] Create final Pull Request.
- [ ] Complete peer review.
- [ ] Complete self-quiz.
- [ ] Complete self-review checklist.
- [ ] Merge completed day-1 work into main.

## Concepts Learned

### 1. Git and GitHub

- Git is a distributed version control system.
- GitHub is a platform for hosting Git repositories
  and collaborating with developers.

### 2. Local and Remote Repositories

- A local repository is stored on my computer.
- A remote repository is hosted on GitHub.
- Git push uploads local commits to GitHub.
- Git fetch downloads remote updates without integrating them.
- Git pull fetches and integrates remote changes.

### 3. Branching Strategy

- A branch provides an independent line of development.
- The main branch maintains integrated work.
- The day-1 branch is used for Day 01 training.
- Separate branches are maintained for daily training.
- Completed work is integrated into main through
  pull requests.
- Temporary branches can be used for isolated experiments.

### 4. Staging and Commits

- The working directory contains project files.
- The staging area contains changes prepared for commit.
- Git add stages file changes.
- Git commit records staged changes in Git history.
- Git push uploads local commits to GitHub.
- Meaningful commit messages describe changes clearly.

### 5. Git Ignore (.gitignore)

- The .gitignore file specifies untracked files
  and directories that Git should ignore.
- It helps avoid committing unnecessary files
  and sensitive information.
- Configured rules for Java, Maven, IDE settings,
  environment files, logs and temporary files.
- .gitignore does not automatically remove
  previously tracked files.

### 6. Git Merge

- Git merge integrates changes from one branch
  into another branch.
- It preserves existing commit history.
- A fast-forward merge occurs when the current
  branch has no divergent commits.
- A merge commit can combine two divergent histories.
- Merge conflicts must be resolved before completing
  a conflicting merge.

### 7. Merge Conflicts

- A merge conflict occurs when Git cannot automatically
  combine incompatible changes.
- Conflicts can occur when two branches modify
  the same line differently.
- HEAD represents the current branch in the conflict.
- Incoming changes represent the branch being merged.
- Conflicts can be resolved manually using VS Code.
- Git add marks a conflicting file as resolved.
- Git commit completes the merge operation.

## Git Commands Practiced

| Command | Purpose |
|---|---|
| git clone | Clone a remote repository |
| git branch | Display local branches |
| git branch day-1 | Create a new branch |
| git switch day-1 | Switch to day-1 branch |
| git branch -a | Display local and remote-tracking branches |
| git branch -vv | Check branch tracking information |
| git remote -v | Display remote repository URLs |
| git fetch origin | Download remote updates |
| git pull --ff-only origin main | Update main using fast-forward only |
| git status | Check repository status |
| git diff | Inspect unstaged changes |
| git add | Stage file changes |
| git diff --staged | Inspect staged changes |
| git commit -m | Commit changes with a message |
| git push | Upload local commits to GitHub |
| git push -u origin day-1 | Push and establish upstream tracking |
| git merge main | Integrate main into current branch |
| git log --oneline -5 | Display five recent commits |
| git status --ignored | Display ignored files |
| git branch day-1-conflict | Create temporary conflict branch |
| git switch day-1-conflict | Switch to temporary branch |
| git merge day-1-conflict | Merge temporary branch into current branch |
| git add Day01/merge-conflict.txt | Stage the resolved conflict file |
| git log --oneline --graph --all | Display branch and merge history |
| git push origin day-1 | Push daily training commits |

## Hands-on Exercises

### Exercise 1: Repository Setup

- Created a public GitHub repository according to
  the office team's instructions.
- Cloned the repository into VS Code.
- Verified the remote repository configuration.

Result: Successful.

### Exercise 2: Branch Creation

- Created the day-1 branch.
- Switched from main to day-1.
- Pushed the branch to GitHub.
- Established upstream tracking.

Result: Successful.

### Exercise 3: GitHub Issue

- Created GitHub Issue #2.
- Added training objectives and task checklist.
- Assigned the issue to myself.

Result: Successful.

### Exercise 4: Staging and Meaningful Commits

- Modified the Day01 README.md file.
- Inspected changes using git diff.
- Staged the modified file.
- Inspected staged changes.
- Created a meaningful commit.
- Pushed the commit to GitHub.
- Verified commit history.

Commit ID: f16b7d0

Commit Message:
docs: document Git concepts and practical observations

Result: Successful.

### Exercise 5: Git Ignore Configuration

- Created a .gitignore file.
- Configured file and directory ignore rules.
- Created test.log and demo.tmp sample files.
- Executed git status.
- Executed git status --ignored.
- Verified that both sample files were ignored.
- Committed and pushed the configuration.

| File | Result |
|---|---|
| .gitignore | Tracked and committed |
| test.log | Ignored |
| demo.tmp | Ignored |

Commit ID: cad1dfa

Result: Successfully configured and tested .gitignore.

### Exercise 6: Merge Conflict Resolution

#### Objective

Understand how merge conflicts occur and how
to resolve them manually.

#### Practical Implementation

1. Created Day01/merge-conflict.txt.
2. Added the original content: Learning Git.
3. Staged and committed the original file.
4. Created a temporary branch named day-1-conflict.
5. Switched to the temporary branch.
6. Modified the original file.
7. Committed the changes.
8. Switched back to day-1.
9. Modified the same line differently.
10. Committed the changes.
11. Merged day-1-conflict into day-1.
12. Successfully generated a deliberate merge conflict.
13. Resolved the conflicting changes.
14. Staged the resolved file.
15. Created a merge resolution commit.
16. Verified the Git commit history.
17. Pushed the changes to GitHub.

#### Original File Content

Learning Git

#### Changes in day-1 Branch

Learning Git commands

#### Changes in day-1-conflict Branch

Learning GitHub collaboration

#### Conflict Generated

```text
<<<<<<< HEAD
Learning Git commands
=======
Learning GitHub collaboration
>>>>>>> day-1-conflict
```

#### Conflict Resolution

Resolved the incompatible changes in VS Code,
staged the resolved file and completed the merge.

#### Git Commands Used

```bash
git branch day-1-conflict
git switch day-1-conflict
git switch day-1
git merge day-1-conflict
git status
git add Day01/merge-conflict.txt
git commit -m "fix: resolve deliberate merge conflict"
git log --oneline --graph --all
git push origin day-1
```

#### Commit History

| Commit ID | Description |
|---|---|
| a2f0c49 | Original merge conflict practice file |
| aa895e2 | Updated GitHub collaboration notes |
| 724a21d | Updated Git commands notes |
| 68243b3 | Resolved deliberate merge conflict |

#### Git History After Resolution

```text
*   68243b3 fix: resolve deliberate merge conflict
|\
| * aa895e2 feat: update GitHub collaboration notes
* | 724a21d feat: update Git commands notes
|/
* a2f0c49 feat: add merge conflict practice file
```

#### Key Learnings

- Different branches maintain independent changes.
- Editing the same line differently can create conflicts.
- Git cannot automatically resolve every conflict.
- Conflicting changes must be resolved manually.
- Staging marks the conflict as resolved.
- A merge commit preserves both branch histories.
- Git log --graph helps visualize merge history.

#### Evidence

[Merge Conflict Resolution Commit](https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/68243b3)

Result: Successfully created, resolved, committed
and pushed a deliberate merge conflict.

### Exercise 7: Merge vs Rebase

Status: Pending practical implementation.

## Practical Observations

- Created and cloned a public repository.
- Created and pushed the day-1 branch.
- Created GitHub Issue #2.
- Identified that local main was behind origin/main.
- Updated main using git pull --ff-only.
- Synchronized day-1 using git merge main.
- Successfully performed a fast-forward merge.
- Practiced staging and meaningful commits.
- Successfully verified ignored files.
- Created an isolated temporary branch.
- Generated a deliberate merge conflict.
- Successfully resolved the merge conflict.
- Verified the merge commit history.
- Pushed the merge resolution to GitHub.

## Challenges and Solutions

### Challenge 1: Invalid Branch Reference

- Problem: Attempted to switch to a branch that
  did not exist.
- Solution: Created the day-1 branch and switched to it.

### Challenge 2: Local Main Branch Behind Remote

- Problem: Local main branch was behind origin/main
  by two commits.
- Solution: Updated the local main branch using
  git pull --ff-only.

### Challenge 3: Directory Deletion Warning

- Problem: Git displayed a directory deletion
  warning while switching branches.
- Solution: Skipped the retry, verified the branch
  status and synchronized the local repository.

### Challenge 4: Git Output Pager

- Problem: Git diff displayed output through a pager.
- Solution: Used the q key to exit the pager.

### Challenge 5: Merge Conflict

- Problem: Both branches modified the same line
  in merge-conflict.txt differently.
- Solution: Resolved the conflicting changes in VS Code,
  staged the resolved file and created a merge commit.
- Result: Successfully completed and pushed
  the merge resolution.

## Self-Check and Verification

- [x] Verified local and remote branches.
- [x] Verified upstream branch tracking.
- [x] Inspected Git diff.
- [x] Verified staged changes.
- [x] Verified commit history.
- [x] Verified ignored files.
- [x] Verified deliberate merge conflict.
- [x] Verified merge conflict resolution commit.
- [x] Verified merge history using git log --graph.
- [x] Verified successful push to GitHub.
- [ ] Verify rebase practical.
- [ ] Complete final repository verification.

## Test Results

| Test | Result |
|---|---|
| Repository cloning | Passed |
| Branch creation | Passed |
| Upstream tracking | Passed |
| Staging and commit | Passed |
| Gitignore verification | Passed |
| Deliberate conflict generation | Passed |
| Conflict resolution | Passed |
| Merge history verification | Passed |
| Remote push verification | Passed |
| Rebase practical | Pending |

Application unit tests: Not applicable to the
Day 01 Git practical exercises.

## Self-Quiz

- Total Questions: 5
- Score: Pending
- Status: Pending
- Independent completion without AI: Pending

## Evidence

- Repository Link: https://github.com/M-lakshman-kumar-reddy/Training-repo
- Branch Link: https://github.com/M-lakshman-kumar-reddy/Training-repo/tree/day-1
- Issue Link: https://github.com/M-lakshman-kumar-reddy/Training-repo/issues/2
- Initial Pull Request: https://github.com/M-lakshman-kumar-reddy/Training-repo/pull/1

### Important Commits

| Activity | Commit ID |
|---|---|
| Initial training documentation | 132f652 |
| Git concepts and practical observations | f16b7d0 |
| Gitignore configuration | cad1dfa |
| Updated training documentation | e5d7a3b |
| Original conflict practice file | a2f0c49 |
| Incoming branch changes | aa895e2 |
| Current branch changes | 724a21d |
| Merge conflict resolution | 68243b3 |

### Evidence Links

- Git Concepts: https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/f16b7d0
- Gitignore: https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/cad1dfa
- Merge Resolution: https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/68243b3
- Final Pull Request Link: Pending
- CI Link: Not configured
- Peer Review Link: Pending
- Conflict Screenshots: Pending attachment

## Self-Review Checklist

- [x] Used meaningful commit messages.
- [x] Maintained day-wise branch.
- [x] Documented concepts learned.
- [x] Configured .gitignore.
- [x] Created deliberate merge conflict.
- [x] Resolved deliberate merge conflict.
- [x] Verified merge commit history.
- [ ] Completed rebase practical.
- [ ] Verified final Git diff.
- [ ] Verified no confidential information is included.
- [ ] Completed peer review.
- [ ] Completed self-quiz.
- [ ] Completed final documentation.

## Remaining Tasks

- Understand merge vs rebase.
- Perform rebase practical.
- Complete final Git diff verification.
- Complete independent self-quiz.
- Complete peer review.
- Create final Pull Request.
- Complete self-review checklist.
- Merge completed day-1 work into main.

## Next Step

Complete remaining Day 01 practical exercises.

Day 02 - Java 21 and Maven Refresh
