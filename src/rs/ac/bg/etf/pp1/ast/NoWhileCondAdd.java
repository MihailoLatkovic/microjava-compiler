// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class NoWhileCondAdd extends WhileCondAdd {

    public NoWhileCondAdd () {
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("NoWhileCondAdd(\n");

        buffer.append(tab);
        buffer.append(") [NoWhileCondAdd]");
        return buffer.toString();
    }
}
