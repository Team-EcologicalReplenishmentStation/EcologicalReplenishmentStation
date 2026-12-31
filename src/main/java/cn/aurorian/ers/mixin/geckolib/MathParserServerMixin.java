package cn.aurorian.ers.mixin.geckolib;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.loading.math.value.Variable;

/** Keeps dedicated-server parsing from linking GeckoLib's client actor queries. */
@Mixin(value = MathParser.class, remap = false)
public abstract class MathParserServerMixin {
    @Unique
    private static final Map<String, Variable> ers$serverVariables = new ConcurrentHashMap<>(Map.of(
            "pi", new Variable("pi", Math.PI),
            "e", new Variable("e", Math.E),
            "nan", new Variable("nan", 0)));

    @Redirect(method = "getVariableFor", at = @At(value = "INVOKE",
            target = "Lsoftware/bernie/geckolib/loading/math/MolangQueries;getVariableFor(Ljava/lang/String;)Lsoftware/bernie/geckolib/loading/math/value/Variable;"))
    private static Variable ers$getServerVariable(String name) {
        return ers$serverVariables.computeIfAbsent(ers$normalize(name), key -> new Variable(key, 0));
    }

    @Redirect(method = "registerVariable", at = @At(value = "INVOKE",
            target = "Lsoftware/bernie/geckolib/loading/math/MolangQueries;registerVariable(Lsoftware/bernie/geckolib/loading/math/value/Variable;)V"))
    private static void ers$registerServerVariable(Variable variable) {
        ers$serverVariables.put(ers$normalize(variable.name()), variable);
    }

    @Redirect(method = "isLikelyVariable", at = @At(value = "INVOKE",
            target = "Lsoftware/bernie/geckolib/loading/math/MolangQueries;isExistingVariable(Ljava/lang/String;)Z"))
    private static boolean ers$hasServerVariable(String name) {
        return ers$serverVariables.containsKey(ers$normalize(name));
    }

    @Unique
    private static String ers$normalize(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (key.length() < 2 || key.charAt(1) != '.') return key;
        return switch (key.charAt(0)) {
            case 'q' -> "query." + key.substring(2);
            case 'v' -> "variable." + key.substring(2);
            case 'c' -> "context." + key.substring(2);
            case 't' -> "temp." + key.substring(2);
            default -> key;
        };
    }
}
