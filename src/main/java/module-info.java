module sn.mouhammad.isi.minisystemebancaire {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires jakarta.persistence;
    requires static lombok;
    requires java.validation;
    requires org.hibernate.orm.core;

    opens sn.mouhammad.isi.minisystemebancaire to javafx.fxml;
    opens sn.mouhammad.isi.minisystemebancaire.entity to org.hibernate.orm.core, javafx.base;
    exports sn.mouhammad.isi.minisystemebancaire;
    opens sn.mouhammad.isi.minisystemebancaire.enumeration to org.hibernate.orm.core;
    exports sn.mouhammad.isi.minisystemebancaire.controller;
    opens sn.mouhammad.isi.minisystemebancaire.controller to javafx.fxml;
}