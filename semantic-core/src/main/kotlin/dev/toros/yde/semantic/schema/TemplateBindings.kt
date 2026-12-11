package dev.toros.yde.semantic.schema

/**
 * ひな型が外から受け取る束縛名。繰り返しの局所的な名前（`$bind`）と `$let` の名前は、その中だけで解決する。
 * onApply は、ひな型が `$apply` する規則名を受け取る（規則の中までたどる呼び出し側が使う）。
 */
internal fun Template.bindNames(onApply: (String) -> Unit = {}): Set<String> {
    val out = LinkedHashSet<String>()
    fun site(s: TemplateSite, local: Set<String>) {
        s.of?.let { name ->
            if (name !in local) out += name
            else require(s.inDoc == null) { "\$bind・\$let の「$name」は入力中の場所か、組み立てた値です。\$in / in で別の出現は選べません" }
        }
    }
    fun conditions(cs: List<TemplateCondition>, local: Set<String>) =
        cs.forEach { c -> c.alternatives.forEach { test -> site(test.site, local); test.operands.filterIsInstance<Template.Copy>().forEach { site(it.site, local) } } }
    fun walk(t: Template, local: Set<String>, outer: Set<String> = local) {
        when (t) {
            is Template.Literal, is Template.Param -> Unit
            is Template.MapOf -> t.entries.forEach { walk(it.second, local) }
            is Template.ListOf -> t.items.forEach { walk(it, local) }
            is Template.Copy -> site(t.site, local)
            is Template.Format -> { site(t.site, local); t.with.forEach { walk(it.second, local) } }
            is Template.MapValue -> walk(t.input, local)
            is Template.First -> t.options.forEach { walk(it, local) }
            is Template.DateOf -> walk(t.input, local)
            is Template.NumberOf -> walk(t.input, local)
            is Template.TrimOf -> walk(t.input, local)
            is Template.CaseOf -> walk(t.input, local)
            is Template.ValueOf -> out += t.expr.binds() - local
            is Template.ViewRows -> { conditions(t.conditions, local); t.params.forEach { walk(it.second, local) } }
            is Template.Each -> { site(t.site, local); t.rows?.let { walk(it, local) }; walk(t.body, local + listOfNotNull(t.bind), local) }
            is Template.Zip -> { t.sites.forEach { site(it.second, local) }; walk(t.body, local, local) }
            // 繰り返しの略記（outer）の渡す値は、繰り返しの外側で計算するので、外側の名前で読む
            is Template.Apply -> { onApply(t.rule); site(t.site, local); t.with.forEach { walk(it.second, if (t.outer) outer else local) } }
            is Template.Concat -> t.parts.forEach { walk(it, local) }
            is Template.Group -> { walk(t.input, local); walk(t.by, local); walk(t.body, local + listOfNotNull(t.bind), local) }
            is Template.EntriesOf -> walk(t.input, local)
            is Template.Compose -> walk(t.input, local)
            is Template.SchemaModel -> walk(t.input, local)
            is Template.Validate -> walk(t.input, local)
            is Template.FieldIssues -> walk(t.input, local)
            is Template.Fail -> walk(t.input, local)
            // 値は書いた順に組み立てる（後の値は前の名前を読める）。名前は本体の中だけで読める
            is Template.Let -> {
                var scope = local
                for ((name, value) in t.bindings) {
                    walk(value, scope)
                    scope = scope + name
                }
                walk(t.body, scope)
            }
            is Template.Guarded -> { conditions(t.conditions, local); walk(t.inner, local) }
        }
    }
    walk(this, emptySet())
    return out
}
