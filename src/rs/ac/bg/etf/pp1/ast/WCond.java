// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class WCond extends WhileCond {

    private Condition Condition;
    private WhileCondAdd WhileCondAdd;

    public WCond (Condition Condition, WhileCondAdd WhileCondAdd) {
        this.Condition=Condition;
        if(Condition!=null) Condition.setParent(this);
        this.WhileCondAdd=WhileCondAdd;
        if(WhileCondAdd!=null) WhileCondAdd.setParent(this);
    }

    public Condition getCondition() {
        return Condition;
    }

    public void setCondition(Condition Condition) {
        this.Condition=Condition;
    }

    public WhileCondAdd getWhileCondAdd() {
        return WhileCondAdd;
    }

    public void setWhileCondAdd(WhileCondAdd WhileCondAdd) {
        this.WhileCondAdd=WhileCondAdd;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Condition!=null) Condition.accept(visitor);
        if(WhileCondAdd!=null) WhileCondAdd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Condition!=null) Condition.traverseTopDown(visitor);
        if(WhileCondAdd!=null) WhileCondAdd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Condition!=null) Condition.traverseBottomUp(visitor);
        if(WhileCondAdd!=null) WhileCondAdd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("WCond(\n");

        if(Condition!=null)
            buffer.append(Condition.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(WhileCondAdd!=null)
            buffer.append(WhileCondAdd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [WCond]");
        return buffer.toString();
    }
}
