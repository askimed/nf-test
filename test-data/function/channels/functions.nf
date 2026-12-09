def singleValue() {
    channel.value(1)
}

def mappedValues() {
    channel.of(1, 2, 3).map { value -> value * 2 }
}

def emptyValues() {
    channel.empty()
}

def fileValues(inputPath) {
    channel.fromPath(inputPath, checkIfExists: true)
}
