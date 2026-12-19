# Cleanup Method

Use an optional `cleanup` block to run Groovy code after an individual test.
Place it inside `test { ... }`, alongside `when` and `then`. It is available in
pipeline, workflow, process, and function tests.

nf-test runs `cleanup` after test execution whether the test passes or fails,
including when an assertion fails. It does not run for skipped tests or with
[`--dry-run`](../cli/test.md#-dry-run). The block can use the
[global variables](global_variables.md), but should not assume the test has
produced its expected outputs.

## Example

The `cleanup` block in this function test prints a marker without modifying
or deleting files.

Create `answer.nf`:

```groovy
def answer() {
    return 42
}
```

Create `answer.nf.test` in the same directory:

```groovy
nextflow_function {
    name "Test answer"
    script "./answer.nf"
    function "answer"

    test("returns 42") {
        then {
            assert function.success
            assert function.result == 42
        }

        cleanup {
            println "cleanup ran for answer"
        }
    }
}
```

Run `nf-test test answer.nf.test` from that directory. If you change the expected
result to `0`, the test fails but still prints the marker. Run
`nf-test test --dry-run answer.nf.test` to see that a dry run does not print it.
