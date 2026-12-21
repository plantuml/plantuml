# teavm-checks

Checks run on the output of the TeaVM compiler, once it is built. There is one
for now, `check_no_coroutines.py`.

## check_no_coroutines.py

`check_no_coroutines.py` fails when the code TeaVM generated for PlantUML still
contains coroutines. It runs in CI on the browser engine (`browser-test.yml`)
and on the C sources (`teavm-c.yml`), where the output is built anyway: a
second check only, the compiler being the first one (see below).

```
python3 tools/teavm-checks/check_no_coroutines.py targets/plantuml-js/build/generated/teavm/js/plantuml.js
python3 tools/teavm-checks/check_no_coroutines.py targets/plantuml-c/build/generated/teavm/c
```

A file argument is a JavaScript output (obfuscated or not), a directory is a C
output. Python 3, standard library only.

### Why

TeaVM emulates Java's blocking calls in single-threaded targets with
coroutines: a method that can suspend (`Thread.sleep`, `Object.wait`,
`Thread.join`, a contended `synchronized` once a thread has been started, an
`@Async` method, `java.net.URL` in JavaScript, which waits for an XHR...) is
compiled to a state machine that can save its locals and resume later, and so
is **every method that can reach it**. One suspension point deep in the call
graph is enough to turn most of PlantUML into such code: about 1,940 methods
in the browser engine before this was removed. The author of TeaVM asked us not
to rely on it, and the C backend fails on some of these methods
(`ArrayIndexOutOfBoundsException` in its transformation).

PlantUML therefore uses none of it. What a rendering needs from JavaScript and
can only get asynchronously is handled by rendering again
(`teavm.js.browser.PendingResources` and `RenderQueue`): the attempt that missed
a resource is discarded, the resource is loaded with JavaScript callbacks, and
the diagram is rendered again from its source. Do not add a thread, a
`wait()`, a `sleep()` or an `@Async` method on a path the TeaVM entry points
(`PlantUMLBrowser`, `PlantUMLHeadless`, and `Run` for the C build) can reach; guard such code with
`TeaVM.isTeaVM()` (or `isJavaScript()` / `isC()`) so that TeaVM drops it.

### What TeaVM guarantees since 0.17

TeaVM 0.17 disables async support by default (the `asyncEnabled` option of the
Gradle plugin, `false` unless set). The build then fails on any reachable
`@Async` method:

```
Method java.lang.Thread.sleep$_asyncCall_$(J)Ljava/lang/Object; is async, but async support is disabled. [...]
    at java.lang.Thread.sleep
    at net.sourceforge.plantuml.teavm.js.headless.PlantUMLHeadless.version(PlantUMLHeadless.java:66)
```

That is now the first guarantee, for the JavaScript and the C targets alike.
**Do not set `asyncEnabled`.** This script remains as a second check on the
output, in case it is ever turned on.

### What is counted

- JavaScript: the state machines of coroutines (`switch ($ptr)`, `switch($p)`
  when obfuscated) and the points where a thread suspends
  (`thread.suspend(`). There must be none. When the output is not
  obfuscated, the names of the coroutines are listed.
- C: the functions that check whether their fiber is resuming
  (`meth_otr_Fiber_isResuming`), outside TeaVM's own runtime. There must be
  none. They are listed with their file.

Up to TeaVM 0.16, TeaVM always emitted its own `Object.monitorEnter()` as a
coroutine (with the `monitorEnterWait()` it suspends in), even when nothing
called it. The script required exactly that one, which also proved that its
patterns still matched what TeaVM writes. With async support disabled, 0.17 no
longer emits it, so that proof is gone: if a TeaVM upgrade renamed `$ptr`,
`thread.suspend` or `Fiber_isResuming`, the script would find nothing and pass.
The compiler check above is what makes that acceptable. To check the patterns
after an upgrade, build once with `asyncEnabled.set(true)` and a `Thread.sleep`
on the path of an entry point: with TeaVM 0.17.0-dev-9, the headless engine
then gives `3 coroutine(s), 2 suspension point(s)` (`jl_Object_monitorEnter`,
`PlantUMLHeadless.version`, `jl_Thread_sleep0`).

Before the coroutines were removed, the script reported 1,939 coroutines and
4 suspension points for the browser engine (`Object.wait`,
`Object.monitorEnterWait`, the XHR of `java.net.URL`, and the Viz.js bridge),
and 1,945 for the headless engine.
