package com.unciv.app.web.teavm;

import org.teavm.vm.spi.TeaVMHost;
import org.teavm.vm.spi.TeaVMPlugin;

/**
 * web-port (build-time): registers {@link ThreadLocalRandomFix} with the TeaVM compiler.
 * Auto-discovered via META-INF/services/org.teavm.vm.spi.TeaVMPlugin (same mechanism gdx-teavm's
 * own WebPlugin uses), so it runs during :web AOT without any TeaCompiler API hook.
 */
public class TeaVMRandomFixPlugin implements TeaVMPlugin {
    @Override
    public void install(TeaVMHost host) {
        host.add(new ThreadLocalRandomFix());
    }
}
