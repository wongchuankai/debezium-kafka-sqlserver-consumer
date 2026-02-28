package com.example.cdcconsumer.entities;

public class EmployeeEvent {
    public Employee before;
    public Employee after;
    public Source source;
    public String op;
    public long ts_ms;
    public Object transaction;

//    public static class Employee {
//        public int EmployeeID;
//        public String FirstName;
//        public String LastName;
//        public String Email;
//        public int HireDate;
//        public String JobTitle;
//        public String Salary;
//        public long CreatedAt;
//        public Long UpdatedAt;
//    }

    public static class Source {
        public String version;
        public String connector;
        public String name;
        public long ts_ms;
        public String snapshot;
        public String db;
        public String sequence;
        public String schema;
        public String table;
        public String change_lsn;
        public String commit_lsn;
        public int event_serial_no;
    }
}
