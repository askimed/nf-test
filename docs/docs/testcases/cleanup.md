# Cleanup

Use `cleanup` inside a `test` block to run Groovy code after that test passes or fails. The closure has access to the same [global variables](global_variables.md) as `when` and `then`. Skipped tests and `--dry-run` do not run cleanup.

This example creates a file in the test's output directory and removes it during cleanup. The deletion also runs if an assertion fails.

```groovy
test("writes a temporary file") {
    when {
        new File(outputDir.toString(), "temporary.txt").text = "example"
    }

    then {
        assert workflow.success
        assert new File(outputDir.toString(), "temporary.txt").text == "example"
    }

    cleanup {
        new File(outputDir.toString(), "temporary.txt").delete()
    }
}
```
