import hashlib
import os
import re
import subprocess
from pathlib import Path
from urllib.parse import quote


TRACKER = Path("PROGRESS_TRACKER.md")
SUBMISSION_PATTERN = re.compile(
    r"^Data Structures & Algorithms/([a-z0-9][a-z0-9-]*)/"
    r"(submission-(\d+)\.java)$"
)
TRACKED_PATH_PATTERN = re.compile(
    r"\(Data%20Structures%20%26%20Algorithms/([^/]+)/submission-\d+\.java\)"
)
TABLE_HEADER = "| Problem | Saved submission | Main concept to practice |"


def added_submissions(before, after):
    if not before or set(before) == {"0"}:
        return []

    result = subprocess.run(
        ["git", "diff", "--diff-filter=A", "--name-only", before, after],
        check=True,
        capture_output=True,
        text=True,
    )
    submissions = {}
    for path in result.stdout.splitlines():
        match = SUBMISSION_PATTERN.fullmatch(path)
        if not match:
            continue
        slug, filename, number = match.groups()
        submission_number = int(number)
        previous = submissions.get(slug)
        if previous is None or submission_number > previous[0]:
            submissions[slug] = (submission_number, filename)
    return submissions


def update_tracker(markdown, submissions):
    tracked_slugs = set(TRACKED_PATH_PATTERN.findall(markdown))
    new_rows = []
    added_slugs = []
    for slug, (_, filename) in sorted(submissions.items()):
        if slug in tracked_slugs:
            continue
        title = " ".join(part.capitalize() for part in slug.split("-"))
        path = quote(
            f"Data Structures & Algorithms/{slug}/{filename}",
            safe="/",
        )
        new_rows.append(
            f"| {title} | [{filename}]({path}) | Needs review | "
            "Unverified | [ ] | [ ] | [ ] |"
        )
        added_slugs.append(slug)

    if not new_rows:
        return markdown, False, []

    lines = markdown.splitlines()
    header_index = next(
        (index for index, line in enumerate(lines) if line.startswith(TABLE_HEADER)),
        None,
    )
    if header_index is None:
        raise ValueError(f"Could not find the progress table header in {TRACKER}")

    insert_at = header_index + 1
    while insert_at < len(lines) and lines[insert_at].startswith("|"):
        insert_at += 1
    lines[insert_at:insert_at] = new_rows
    return "\n".join(lines) + "\n", True, added_slugs


def main():
    submissions = added_submissions(
        os.environ.get("PUSH_BEFORE", ""),
        os.environ["PUSH_AFTER"],
    )
    if not submissions:
        print("No newly added Java submissions found in this push.")
        return

    markdown = TRACKER.read_text(encoding="utf-8")
    updated, changed, added_slugs = update_tracker(markdown, submissions)
    if changed:
        TRACKER.write_text(updated, encoding="utf-8", newline="\n")
        print("Added tracker rows for newly synced problems.")
        for slug in added_slugs:
            print(f"- {slug}")
    else:
        print("All submitted problem folders are already in the tracker.")

    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        output.write(f"changed={str(changed).lower()}\n")
        if changed:
            batch_key = hashlib.sha256(
                "|".join(added_slugs).encode("utf-8")
            ).hexdigest()[:12]
            output.write(
                f"branch=automation/neetcode-progress-{batch_key}\n"
            )


if __name__ == "__main__":
    main()
