// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class Gl extends GlNAdd {

    private GlNAdd GlNAdd;
    private String varName;

    public Gl (GlNAdd GlNAdd, String varName) {
        this.GlNAdd=GlNAdd;
        if(GlNAdd!=null) GlNAdd.setParent(this);
        this.varName=varName;
    }

    public GlNAdd getGlNAdd() {
        return GlNAdd;
    }

    public void setGlNAdd(GlNAdd GlNAdd) {
        this.GlNAdd=GlNAdd;
    }

    public String getVarName() {
        return varName;
    }

    public void setVarName(String varName) {
        this.varName=varName;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(GlNAdd!=null) GlNAdd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(GlNAdd!=null) GlNAdd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(GlNAdd!=null) GlNAdd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Gl(\n");

        if(GlNAdd!=null)
            buffer.append(GlNAdd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(" "+tab+varName);
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Gl]");
        return buffer.toString();
    }
}
