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

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * This class consists of static methods to validate the placement of the '@AssignColumn' annotation.
 */
public final class AnnotationValidators {

    private AnnotationValidators() {}

    /**
     * Validate the specified method (or record-component's accessor method) for proper placement of the '@AssignColumn'
     * annotation. If the 'throwException' options is 'true', an 'IllegalStateException' will be thrown if the
     * validation fails; otherwise 'false' to just return a boolean informing if the validation passes or not.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation is proper.
     * @param throwException            'true' to throw an 'IllegalStateException' if the validation fails; otherwise
     *                                  'false' to just return a boolean informing if the validation passed or not.
     * @return                          'true' if the validation passes; otherwise 'false'.
     * @throws IllegalStateException    when the 'throwException' parameter is true and the method annotated with the
     *                                  '@AssignColumn' is not public, is a void method, or have any arguments.
     */
    public static boolean validateAssignColumn(Method method, boolean throwException) throws IllegalStateException {
        if (!method.isAnnotationPresent(AssignColumn.class)
            || !Modifier.isPublic(method.getModifiers())
            || method.getParameterCount() > 0
            || method.getReturnType().equals(Void.TYPE)) {

            if (throwException) {
                throw new IllegalStateException(
                    "Method annotated with '@AssignColumn' should be public, return a value, and not have arguments.");
            }
            return false;
        }
        return true;
    }

    /**
     * Validate the specified method (or record-component's accessor method) for proper placement of the '@AssignColumn'
     * annotation. An 'IllegalStateException' will be thrown if the validation fails; otherwise, 'true' will be returned
     * if the validation passes.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation is proper.
     * @return                          only 'true' if the validation passes (no 'false' is returned since an
     *                                  'IllegalStateException' will be thrown if the validation fails).
     * @throws IllegalStateException    the method annotated with the '@AssignColumn' is not public, is a void method,
     *                                  or have any arguments.
     */
    public static boolean validateAssignColumn(Method method) throws IllegalStateException {
        return AnnotationValidators.validateAssignColumn(method, true);
    }
}
