/*********************************************************************************
 * Copyright © 2026 Janty Azmat. All Rights Reserved.
 * --
 * DISCLAIMER:
 * THIS DISCLAIMER IS NOT A LICENSE AND DOES NOT GRANT ANY RIGHTS OR PERMISSIONS.
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS “AS IS”
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 ********************************************************************************/

package org.eu.azmat.ezlibs.eztableview.annotation;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.eu.azmat.ezlibs.eztableview.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

class AnnotationValidatorsTest {

    @Test
    void validateAssignColumnAnnotation_WhenProvidedBogusAnnotation_ShouldThrowException() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                         "getBogusReturn", "getBogusParam" -> assertThrowsExactly(
                             IllegalStateException.class, () -> AnnotationValidators.validateAssignColumn(method)
                    );
                    case "getBogusNoAnnotation" -> {
                        assertDoesNotThrow(() -> AnnotationValidators.validateAssignColumn(method));
                        assertFalse(AnnotationValidators.validateAssignColumn(method));
                    }
                    case "isSingle", "getAge", "getName", "isWithRatio" -> {
                        assertDoesNotThrow(() -> AnnotationValidators.validateAssignColumn(method));
                        assertTrue(AnnotationValidators.validateAssignColumn(method));
                    }
                }
            });
    }

    @Test
    void validateAssignColumnAnnotation_WhenNoThrowProvidedBogusAnnotation_ShouldConditionallyFilter() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusNoAnnotation", "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                         "getBogusReturn", "getBogusParam" -> assertFalse(
                             AnnotationValidators.validateAssignColumn(method, false));
                    case "isSingle", "getAge", "getName", "isWithRatio" -> assertTrue(
                        AnnotationValidators.validateAssignColumn(method, false));
                }
            });
    }

    @Test
    void validateAssignColumnAndExtract_WhenProvidedBogusAnnotation_ShouldThrowException() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                         "getBogusReturn", "getBogusParam" -> assertThrowsExactly(IllegalStateException.class,
                            () -> AnnotationValidators.validateAssignColumnAndExtract(method));
                    case "getBogusNoAnnotation" -> {
                        assertDoesNotThrow(() -> AnnotationValidators.validateAssignColumnAndExtract(method));
                        assertNull(AnnotationValidators.validateAssignColumnAndExtract(method));
                    }
                    case "isSingle", "getAge", "getName", "isWithRatio" -> {
                        assertDoesNotThrow(() -> AnnotationValidators.validateAssignColumnAndExtract(method));
                        assertNotNull(AnnotationValidators.validateAssignColumnAndExtract(method));
                        assertInstanceOf(
                            AssignColumn.class, AnnotationValidators.validateAssignColumnAndExtract(method));
                    }
                }
            });
    }

    @Test
    void validateAssignColumnAndExtract_WhenNoThrowProvidedBogusAnnotation_ShouldReturnNull() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusNoAnnotation", "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                         "getBogusReturn", "getBogusParam" -> assertNull(
                             AnnotationValidators.validateAssignColumnAndExtract(method, false));
                    case "isSingle", "getAge", "getName", "isWithRatio" -> {
                        assertNotNull(AnnotationValidators.validateAssignColumnAndExtract(method, false));
                        assertInstanceOf(
                            AssignColumn.class, AnnotationValidators.validateAssignColumnAndExtract(method));
                    }
                }
            });
    }
}
