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
     * Validate the specified method (or record-component's accessor method) for existence and proper placement of the
     * '@AssignColumn' annotation. It returns 'true' if validation passes; otherwise 'false'. If the 'throwException'
     * options is 'true', an 'IllegalStateException' will be thrown if the '@AssignColumn' annotation exists improperly.
     * A method is improperly annotated when the method is not public, is a void method, or have any arguments.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation exist and is proper.
     * @param throwException            'true' to throw an 'IllegalStateException' if the '@AssignColumn' annotation
     *                                  exists improperly.
     * @return                          'true' if the validation passes; otherwise 'false'.
     * @throws IllegalStateException    when the 'throwException' parameter is set to 'true' and the method is
     *                                  improperly annotated with the '@AssignColumn' annotation.
     */
    public static boolean validateAssignColumn(Method method, boolean throwException) throws IllegalStateException {

        if (!method.isAnnotationPresent(AssignColumn.class)) {
            return false;
        }
        if (!Modifier.isPublic(method.getModifiers())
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
     * Validate the specified method (or record-component's accessor method) for existence and proper placement of the
     * '@AssignColumn' annotation. It returns 'true' if validation passes; otherwise 'false'. An 'IllegalStateException'
     * will be thrown if the '@AssignColumn' annotation exists improperly. A method is improperly annotated when the
     * method is not public, is a void method, or have any arguments.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation exist and is proper.
     * @return                          'true' if the validation passes; otherwise 'false'.
     * @throws IllegalStateException    when the method is improperly annotated with the '@AssignColumn' annotation.
     */
    public static boolean validateAssignColumn(Method method) throws IllegalStateException {
        return AnnotationValidators.validateAssignColumn(method, true);
    }

    /**
     * Validate the specified method (or record-component's accessor method) for existence and proper placement of the
     * '@AssignColumn' annotation. It returns the '@AssignColumn' annotation object if the validation succeeds (can be
     * used for quicker checking of annotation properties); otherwise 'null' is returned. If the 'throwException'
     * options is 'true', an 'IllegalStateException' will be thrown if the '@AssignColumn' annotation exists improperly.
     * A method is improperly annotated when the method is not public, is a void method, or have any arguments.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation exist and is proper.
     * @param throwException            'true' to throw an 'IllegalStateException' if the '@AssignColumn' annotation
     *                                  exists improperly.
     * @return                          the '@AssignColumn' annotation object if the validation succeeds, or a 'null' if
     *                                  the validation fails.
     * @throws IllegalStateException    when the 'throwException' parameter is set to 'true' and the method is
     *                                  improperly annotated with the '@AssignColumn' annotation.
     */
    public static AssignColumn validateAssignColumnAndExtract(
            Method method, boolean throwException) throws IllegalStateException {

        return method.isAnnotationPresent(AssignColumn.class)
                && AnnotationValidators.validateAssignColumn(method, throwException)
            ? method.getAnnotation(AssignColumn.class) : null;
    }

    /**
     * Validate the specified method (or record-component's accessor method) for existence and proper placement of the
     * '@AssignColumn' annotation. It returns the '@AssignColumn' annotation object if the validation succeeds (can be
     * used for quicker checking of annotation properties); otherwise 'null' is returned. An 'IllegalStateException'
     * will be thrown if the '@AssignColumn' annotation exists improperly. A method is improperly annotated when the
     * method is not public, is a void method, or have any arguments.
     *
     * @param method                    the method (or record-component's accessor method) to check if its placement of
     *                                  the '@AssignColumn' annotation is proper.
     * @return                          the '@AssignColumn' annotation object if the validation succeeds.
     * @throws IllegalStateException    when the method annotated with the '@AssignColumn' is not public, is a void
     *                                  method, or have any arguments.
     */
    public static AssignColumn validateAssignColumnAndExtract(Method method) throws IllegalStateException {
        return validateAssignColumnAndExtract(method, true);
    }
}
