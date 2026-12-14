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
- [ ] Create and resolve merge conflict.
- [ ] Understand merge vs rebase.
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
- Git fetch downloads remote updates.
- Git pull fetches and integrates remote changes.

### 3. Branching Strategy

- A branch provides an independent line of development.
- The main branch maintains integrated work.
- The day-1 branch is used for Day 01 training.
- Separate branches are maintained for daily training.
- Completed work is integrated into main through
  pull requests.

### 4. Staging and Commits

- The working directory contains project files.
- The staging area contains changes prepared for commit.
- Git add moves changes into the staging area.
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
| git push | Upload commits to GitHub |
| git push -u origin day-1 | Push and establish upstream tracking |
| git merge main | Integrate main into current branch |
| git log --oneline -5 | Display five recent commits |
| git status --ignored | Display ignored files |

## Hands-on Exercises

### Exercise 1: Repository Setup

- Created a public GitHub repository.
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

| File | Result |
|---|---|
| .gitignore | Untracked before staging |
| test.log | Ignored |
| demo.tmp | Ignored |

Result: Successfully configured and tested .gitignore.

### Exercise 6: Merge Conflict Resolution

Status: Pending.

### Exercise 7: Merge vs Rebase

Status: Pending.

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

## Self-Check and Verification

- [x] Verified local and remote branches.
- [x] Verified upstream branch tracking.
- [x] Inspected Git diff.
- [x] Verified staged changes.
- [x] Verified commit history.
- [x] Verified ignored files.
- [ ] Verify merge conflict resolution.
- [ ] Complete final repository verification.

## Self-Quiz

- Total Questions: 5
- Score: Pending
- Status: Pending

## Evidence

- Repository Link: https://github.com/M-lakshman-kumar-reddy/Training-repo
- Branch Link: https://github.com/M-lakshman-kumar-reddy/Training-repo/tree/day-1
- Issue Link: https://github.com/M-lakshman-kumar-reddy/Training-repo/issues/2
- Initial Pull Request: https://github.com/M-lakshman-kumar-reddy/Training-repo/pull/1
- Commit Link: https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/f16b7d0
- Final Pull Request Link: Pending
- CI Link: Not configured
- Peer Review Link: Pending

## Self-Review Checklist

- [x] Used meaningful commit messages.
- [x] Maintained day-wise branch.
- [x] Documented concepts learned.
- [x] Configured .gitignore.
- [ ] Resolved deliberate merge conflict.
- [ ] Verified final Git diff.
- [ ] Verified no confidential information is included.
- [ ] Completed peer review.
- [ ] Completed final documentation.

## Next Step

Complete remaining Day 01 practical exercises.

Day 02 - Java 21 and Maven Refresh
