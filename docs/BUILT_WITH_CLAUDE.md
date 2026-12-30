# Built with Claude Code

Most of this repository was written by Claude Code (Claude Opus 5.6) under Juan's direction. Commits made with it carry a `Co-Authored-By` line.

## Who did what

**Juan**

- Had the idea: compare paying in cash with a down payment plus investing, over the short, medium and long term.
- Asked for a plan before any code, reviewed it and approved it.
- Set the rules of the comparison. The first version also invested money every month. Juan saw that this did not match the real decision and changed it: the savings are the only money, part is reserved for instalments and the rest is invested in one go.
- Tried each version and asked for changes: a program that opens with a double click, English as a second language, aligned fields and a page with more personality.
- Set the limits: work on a branch, small commits, no pushes to `main`, no force pushes, and Juan does the merge.

**Claude**

- Found that the initial data model answered a different question (renting and saving before buying) and proposed replacing it.
- Wrote the engine, the API, the web page, the tests and these documents.
- Chose the details nobody had specified: Spanish savings tax, the break-even return, the four scenarios, and what happens when the savings run out.

## How it was checked

- Unit tests use cases that can be worked out by hand. With no investment return, for example, the mortgage plan must lose exactly the interest it paid.
- Other tests check properties: house price growth must not change the difference, and the winner must flip around the break-even return.
- The page was opened in headless Chrome at desktop and phone widths, in light and dark mode, with valid and invalid inputs. That caught two problems on phones: scenario amounts pushed off screen and overlapping axis labels.
- The Windows program was launched for real: it started, answered requests, reused the running copy on a second launch, and left no process behind when closed.

No financial professional has reviewed the model. Its limits are listed in [MODEL.md](MODEL.md).

## Working on it with Claude Code

[CLAUDE.md](../CLAUDE.md) holds the project's commands and rules, and Claude Code reads it at the start of each session.
