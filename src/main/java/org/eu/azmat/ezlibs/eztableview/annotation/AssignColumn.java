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
 * This annotation have several uses in regard to assigning a property-getter/method to a table column on a
 * 'EzTableView' object. When setting the 'onlyUseAnnotatedProps' to 'true' on the 'EzTableView' object, only the
 * property-getters/methods annotated with this annotation will be assigned to a column (the other uses don't need the
 * 'onlyUseAnnotatedProps' to be 'true').
 * The 'value' annotation property specifies the ordering of the resulting column between other columns. When setting
 * the 'columnHeader' too, the resulting assigned column will have its header text set to this value no matter what the
 * property/method name is (default is the property/method name). The annotation property 'columnParentHeader' can be
 * used to group several resulting columns as sub-columns for a new parent column specifies by this annotation property.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Documented
public @interface AssignColumn {

    /**
     * The default value for column order if the order was not specified (unordered).
     */
    int UNORDERED = Integer.MAX_VALUE;

    /**
     * The default behavior of the value of this annotation is the ordering of the resulting column, where they will be
     * ordered according to this value.
     *
     * @return  the ordering of the resulting column between other columns (lower is become first).
     */
    int value() default AssignColumn.UNORDERED;

    /**
     * When setting this annotation property, the resulting assigned column will have its header text set to this value
     * no matter what the property/method name is (default is the property/method name).
     *
     * @return  the header text for the resulting assigned column.
     */
    String columnHeader() default "";

    /**
     * This annotation property can be used to group several resulting columns as sub-columns for a new parent column
     * specifies by this annotation property.
     *
     * @return  the column's header text for the new parent column that will group the resulting assigned sub-column.
     */
    String columnParentHeader() default "";

    /**
     * This annotation property can be used to set the assigned column's width to the specified ratio of the width of
     * the containing 'EzTableView' object if its value is greater than zero. If its value is less than zero, then its
     * absolute value will be used as the column's width (not as a ratio). The default value of '0.0' means ignoring
     * this annotation property value.
     *
     * @return  the specified ratio of the width of the containing 'EzTableView' object.
     */
    double columnWidthRatio() default 0.0;
}
