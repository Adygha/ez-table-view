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
 * TODO: JavaDoc
 */
public final class AnnotationValidators {

    private AnnotationValidators() {}

    /**
     * TODO: JavaDoc
     *
     * @param method            TODO: JavaDoc
     * @param isThrowException  TODO: JavaDoc
     * @return                  TODO: JavaDoc
     */
    public static boolean validateAssignColumn(Method method, boolean isThrowException) {
        if (!method.isAnnotationPresent(AssignColumn.class)
            || !Modifier.isPublic(method.getModifiers())
            || method.getParameterCount() > 0
            || method.getReturnType().equals(Void.TYPE)) {
            if (isThrowException) {
                throw new IllegalStateException("Method annotated with @" + AssignColumn.class.getSimpleName()
                    + " should be public, return a value, and should not have any argument.");
            }
            return false;
        }
        return true;
    }

    /**
     * TODO: JavaDoc
     *
     * @param method    TODO: JavaDoc
     * @return          TODO: JavaDoc
     */
    public static boolean validateAssignColumn(Method method) {
        return AnnotationValidators.validateAssignColumn(method, true);
    }
}
