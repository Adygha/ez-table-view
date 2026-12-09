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

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.framework.junit5.TestFx;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.eu.azmat.ezlibs.eztableview.TestClasses.*;
import static org.testfx.assertions.api.Assertions.assertThat;

@ExtendWith(ApplicationExtension.class)
class EzTableViewTestFXTest {
    private AnchorPane root;
    private EzTableView<AnnotatedArticle> ezTableView;
    private Button button;
    private int i;
    private Random random;

    @Start
    private void start(Stage stage) {
        ObservableList<AnnotatedArticle> data = FXCollections.observableArrayList();
        this.random = new Random();
        data.add(new AnnotatedArticle("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        data.add(new AnnotatedArticle("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        data.add(new AnnotatedArticle("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        this.ezTableView = new EzTableView<>(data, true);
        this.button = new Button("Put Table");
        this.root = new AnchorPane(button);

        AnchorPane.setTopAnchor(this.ezTableView, 5.0);
        AnchorPane.setLeftAnchor(this.ezTableView, 5.0);
        AnchorPane.setBottomAnchor(this.ezTableView, 50.0);
        AnchorPane.setRightAnchor(this.ezTableView, 5.0);

        AnchorPane.setLeftAnchor(this.button, 5.0);
        AnchorPane.setBottomAnchor(this.button, 5.0);
        AnchorPane.setRightAnchor(this.button, 5.0);

        this.root.getChildren().add(this.ezTableView);
        this.button.setOnAction(_ -> this.ezTableView.getItems().add(new AnnotatedArticle("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean())));
        stage.setScene(new Scene(this.root, 800.0, 440.0));
        stage.setAlwaysOnTop(true);
        stage.show();
    }

    @TestFx
    void ezTableView_VariedTest(FxRobot robot) {
        assertThat(this.root).hasExactlyNumChildren(2);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
        robot.clickOn(this.button);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
        robot.clickOn(this.button);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
    }
}
