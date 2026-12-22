// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class GlN extends VarDecl {

    private Type Type;
    private GlNAdd GlNAdd;

    public GlN (Type Type, GlNAdd GlNAdd) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.GlNAdd=GlNAdd;
        if(GlNAdd!=null) GlNAdd.setParent(this);
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
    }

    public GlNAdd getGlNAdd() {
        return GlNAdd;
    }

    public void setGlNAdd(GlNAdd GlNAdd) {
        this.GlNAdd=GlNAdd;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Type!=null) Type.accept(visitor);
        if(GlNAdd!=null) GlNAdd.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Type!=null) Type.traverseTopDown(visitor);
        if(GlNAdd!=null) GlNAdd.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Type!=null) Type.traverseBottomUp(visitor);
        if(GlNAdd!=null) GlNAdd.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("GlN(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(GlNAdd!=null)
            buffer.append(GlNAdd.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [GlN]");
        return buffer.toString();
    }
}
