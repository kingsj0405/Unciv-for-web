package com.unciv.app.web.teavm;

import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.MethodHolder;
import org.teavm.model.emit.ProgramEmitter;

/**
 * web-port (build-time, runs on the JVM during TeaVM AOT — never compiled to JS).
 *
 * TeaVM's java.util.concurrent.ThreadLocalRandom.setSeed(long) throws UnsupportedOperationException.
 * Because java.util.Random(long)'s constructor calls the overridable setSeed() for subclasses, the
 * static initializer that builds ThreadLocalRandom's singleton throws, leaving ThreadLocalRandom.current()
 * returning null. Kotlin's Random.Default (and therefore Collection.random()/ etc.) routes through
 * ThreadLocalRandom.current() and breaks game-wide ("current(...) must not be null").
 *
 * This transformer rewrites setSeed's body to a no-op so the singleton constructs and RNG works.
 * Seeded RNG (java.util.Random(seed) / kotlin.random.Random(seed)) already works on TeaVM and is unaffected.
 */
public class ThreadLocalRandomFix implements ClassHolderTransformer {
    @Override
    public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
        if (!cls.getName().equals("java.util.concurrent.ThreadLocalRandom")) return;
        for (MethodHolder method : cls.getMethods()) {
            if (method.getName().equals("setSeed") && method.parameterCount() == 1) {
                ProgramEmitter pe = ProgramEmitter.create(method, context.getHierarchy());
                pe.exit();
            }
        }
    }
}
