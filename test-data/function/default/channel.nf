def return_channel(items) {
    if (items instanceof String) {
        return Channel.value(file(items))
    }
    return Channel.fromList(items)
}
