// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class CondF extends CondFact {

    private Expr Expr;
    private CondFactAdd CondFactAdd;

    public CondF (Expr Expr, CondFactAdd CondFactAdd) {
        this.Expr=Expr;
        if(Expr!=null) Expr.setParent(this);
        this.CondFactAdd=CondFactAdd;
        if(CondFactAdd!=null) CondFactAdd.setParent(this);
    }

    public Expr getExpr() {
        return Expr;
    }

    public void setExpr(Expr Expr) {
        this.Expr=Expr;
    }

    public CondFactAdd getCondFactAdd() {
        return CondFactAdd;
    }

    public void setCondFactAdd(CondFactAdd CondFactAdd) {
        this.CondFactAdd=CondFactAdd;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Expr!=null) Expr.accept(visitor);
        if(CondFactAdd!=null) CondFactAdd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Expr!=null) Expr.traverseTopDown(visitor);
        if(CondFactAdd!=null) CondFactAdd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Expr!=null) Expr.traverseBottomUp(visitor);
        if(CondFactAdd!=null) CondFactAdd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("CondF(\n");

        if(Expr!=null)
            buffer.append(Expr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CondFactAdd!=null)
            buffer.append(CondFactAdd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [CondF]");
        return buffer.toString();
    }
}
