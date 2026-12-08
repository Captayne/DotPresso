# Third-party dependencies / Drittanbieter-Abhängigkeiten

Connect's source is separate from the dependencies fetched by Gradle. Upstream
licenses and notices continue to apply. This list describes direct dependencies;
their transitive dependencies and bundled notices are also part of a binary build.

Die Connect-Quellen sind von den durch Gradle geladenen Abhängigkeiten getrennt.
Deren Lizenzen und Hinweise gelten weiter. Die Tabelle nennt direkte Abhängigkeiten;
zu einem Binärbuild gehören auch transitive Abhängigkeiten und mitgelieferte Hinweise.

| Component | Version | Upstream / Lizenzinformation |
| --- | --- | --- |
| Kotlin | 2.2.10 | [Kotlin license](https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt), Apache-2.0 |
| Gradle wrapper/runtime | 9.4.1 | [Gradle license](https://github.com/gradle/gradle/blob/master/LICENSE), Apache-2.0 and bundled notices |
| Android Gradle Plugin | 9.2.1 | [Android tools](https://android.googlesource.com/platform/tools/base/), Android SDK/build-tool terms also apply |
| Bouncy Castle bcprov-jdk18on | 1.87 | [Bouncy Castle license](https://www.bouncycastle.org/about/license/), MIT-style license |
| jsoup | 1.24.1 | [jsoup license](https://github.com/jhy/jsoup/blob/jsoup-1.24.1/LICENSE), MIT; notice bundled in app assets |
| Desugar JDK libraries NIO | 2.1.5 | [upstream license](https://github.com/google/desugar_jdk_libs/blob/master/LICENSE), bundled in app assets |
| AndroidX Core | 1.15.0 | [AndroidX](https://android.googlesource.com/platform/frameworks/support/), Apache-2.0 |
| Google Play services code scanner | 16.1.0 | [Scanner documentation](https://developers.google.com/ml-kit/vision/barcode-scanning/code-scanner), Google SDK/service terms |
| JUnit | 4.13.2, tests only | [JUnit license](https://github.com/junit-team/junit4/blob/main/LICENSE-junit.txt), EPL-1.0 |
| Python cryptography | 50.0.2, optional vector verification | [cryptography license](https://github.com/pyca/cryptography/blob/main/LICENSE), Apache-2.0 OR BSD-3-Clause |

The Google scanner implementation resides in Google Play services. Publishing
Connect source does not publish that implementation or make the dependency an
open-source scanner. The reusable transport and CLI have no Google Play dependency.

Die Scanner-Implementierung liegt in Google Play Services. Die Veröffentlichung
der Connect-Quellen veröffentlicht diesen Fremdcode nicht und macht ihn nicht zu
einem quelloffenen Scanner. Transportbibliothek und CLI benötigen keine Google Play Services.

DotPresso Core is proprietary and not included. The DotPresso name and product
artwork remain subject to their owner's rights; no trademark grant is implied.
Core ist geschlossen und nicht enthalten. Name und Produktgrafiken unterliegen
weiterhin den Rechten ihres Eigentümers; eine Markenfreigabe wird nicht behauptet.
