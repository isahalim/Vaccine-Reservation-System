CREATE TABLE Caregivers (
    Username varchar(255),
    Salt bytea,
    Hash bytea,
    PRIMARY KEY (Username)
);

CREATE TABLE Patients (
    Username varchar(255),
    Salt bytea,
    Hash bytea,
    PRIMARY KEY (Username)
);

CREATE TABLE Availabilities (
    Time date,
    Username varchar(255),
    PRIMARY KEY (Time, Username),
    FOREIGN KEY (Username) REFERENCES Caregivers(Username)
);

CREATE TABLE Vaccines (
    Name varchar(255),
    Doses int,
    PRIMARY KEY (Name)
);

CREATE TABLE Reservations (
    ID SERIAL PRIMARY KEY,
    Time date,
    CaregiverName varchar(255),
    PatientName varchar(255),
    VaccineName varchar(255),
    FOREIGN KEY (CaregiverName) REFERENCES Caregivers(Username),
    FOREIGN KEY (PatientName) REFERENCES Patients(Username),
    FOREIGN KEY (VaccineName) REFERENCES Vaccines(Name)
);