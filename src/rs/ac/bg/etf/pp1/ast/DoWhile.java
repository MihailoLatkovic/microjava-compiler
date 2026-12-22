// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class DoWhile extends Matched {

    private DoW DoW;
    private Statement Statement;
    private WhileCond WhileCond;

    public DoWhile (DoW DoW, Statement Statement, WhileCond WhileCond) {
        this.DoW=DoW;
        if(DoW!=null) DoW.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
        this.WhileCond=WhileCond;
        if(WhileCond!=null) WhileCond.setParent(this);
    }

    public DoW getDoW() {
        return DoW;
    }

    public void setDoW(DoW DoW) {
        this.DoW=DoW;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public WhileCond getWhileCond() {
        return WhileCond;
    }

    public void setWhileCond(WhileCond WhileCond) {
        this.WhileCond=WhileCond;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DoW!=null) DoW.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
        if(WhileCond!=null) WhileCond.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DoW!=null) DoW.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
        if(WhileCond!=null) WhileCond.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DoW!=null) DoW.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        if(WhileCond!=null) WhileCond.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("DoWhile(\n");

        if(DoW!=null)
            buffer.append(DoW.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(WhileCond!=null)
            buffer.append(WhileCond.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [DoWhile]");
        return buffer.toString();
    }
}
