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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * TODO: JavaDoc
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Documented
public @interface AssignColumn {

    /**
     * TODO: JavaDoc
     */
    int UNORDERED = Integer.MAX_VALUE;

    /**
     * TODO: JavaDoc
     *
     * @return  TODO: JavaDoc
     */
    int value() default AssignColumn.UNORDERED;

    /**
     * TODO: JavaDoc
     *
     * @return  TODO: JavaDoc
     */
    String columnHeader() default "";

    /**
     * TODO: JavaDoc
     *
     * @return  TODO: JavaDoc
     */
    String columnParentHeader() default "";
}
