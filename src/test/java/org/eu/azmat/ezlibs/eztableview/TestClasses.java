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

package org.eu.azmat.ezlibs.eztableview;

import org.eu.azmat.ezlibs.eztableview.annotation.AssignColumn;

public final class TestClasses {

    private TestClasses() {}

    public record RecordArticle(String name, int age, boolean single) {}

    public record AnnotatedRecordArticle(@AssignColumn(0) String name, @AssignColumn(2) int age, @AssignColumn(1) boolean single) {}

    public record NotFullyAnnotatedRecordArticle(@AssignColumn(0) String name, @AssignColumn(1) int age, boolean single) {}

    @SuppressWarnings("unused")
    public static class Article {
        private String name;
        private int age;
        private boolean single;

        public Article(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    @SuppressWarnings("unused")
    public static class AnnotatedArticle {
        private String name;
        private int age;
        private boolean single;

        public AnnotatedArticle(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        @AssignColumn(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @AssignColumn(2)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(1)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    @SuppressWarnings("unused")
    public static class NotFullyAnnotatedArticle {
        private String name;
        private int age;
        private boolean single;

        public NotFullyAnnotatedArticle(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        @AssignColumn(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(1)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    @SuppressWarnings("unused")
    public static class FullNameArticle {
        private String firstName;
        private String lastName;
        private int age;
        private boolean single;

        public FullNameArticle(String firstName, String lastName, int age, boolean single) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
            this.single = single;
        }

        @AssignColumn(value = 0, columnParentHeader = "Full Name")
        public String getFirstName() {
            return this.firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        @AssignColumn(value = 1, columnParentHeader = "Full Name")
        public String getLastName() {
            return this.lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        @AssignColumn(2)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(3)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    @SuppressWarnings("unused")
    public static class BogusAnnotated {

        @AssignColumn(0)
        public String getName() {
            return "Name";
        }

        @AssignColumn(1)
        public int getAge() {
            return 33;
        }

        @AssignColumn
        public boolean isSingle() {
            return true;
        }

        @AssignColumn
        public boolean getBogusParam(boolean isBogus) {
            return isBogus;
        }

        @AssignColumn(2)
        public void getBogusReturn() {
            IO.println("Should Not Pass.");
        }

        @AssignColumn(1)
        private int getBogusPrivate() {
            return 44;
        }

        @AssignColumn(1)
        int getBogusDefaultModifier() {
            return 55;
        }

        @AssignColumn(1)
        protected int getBogusProtected() {
            return 66;
        }

        public boolean getBogusNoAnnotation() {
            return true;
        }
    }
}
