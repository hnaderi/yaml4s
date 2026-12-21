/*
 * Copyright 2023 Hossein Naderi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tests

import dev.hnaderi.yaml4s._

class SnakeYamlTestSuite extends BackendTestSuite(SnakeYaml) {
  test("duplicate keys return a failure instead of throwing") {
    val result =
      scala.util.Try(SnakeYaml.parse[YAML]("a: 1\na: 2"))
    assert(result.isSuccess, "parse threw: " + result.failed.get)
    val parsed = result.get
    assert(parsed.isLeft, parsed.toString)
    val err = parsed.left.toOption.get
    assert(
      err.isInstanceOf[ParsingFailure],
      "expected ParsingFailure, got " + err.getClass.getName
    )
    assert(
      err.getCause != null && err.getCause.getClass.getName
        .contains("DuplicateKey"),
      "expected DuplicateKey cause, got " + String.valueOf(err.getCause)
    )
  }
}
