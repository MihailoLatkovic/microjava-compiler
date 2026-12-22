// generated with ast extension for cup
// version 0.8
// 13/9/2025 21:22:52


package rs.ac.bg.etf.pp1.ast;

public class VarDeclarations1 extends VarDeclList1 {

    private VarDeclList1 VarDeclList1;
    private VarDecl1 VarDecl1;

    public VarDeclarations1 (VarDeclList1 VarDeclList1, VarDecl1 VarDecl1) {
        this.VarDeclList1=VarDeclList1;
        if(VarDeclList1!=null) VarDeclList1.setParent(this);
        this.VarDecl1=VarDecl1;
        if(VarDecl1!=null) VarDecl1.setParent(this);
    }

    public VarDeclList1 getVarDeclList1() {
        return VarDeclList1;
    }

    public void setVarDeclList1(VarDeclList1 VarDeclList1) {
        this.VarDeclList1=VarDeclList1;
    }

    public VarDecl1 getVarDecl1() {
        return VarDecl1;
    }

    public void setVarDecl1(VarDecl1 VarDecl1) {
        this.VarDecl1=VarDecl1;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarDeclList1!=null) VarDeclList1.accept(visitor);
        if(VarDecl1!=null) VarDecl1.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarDeclList1!=null) VarDeclList1.traverseTopDown(visitor);
        if(VarDecl1!=null) VarDecl1.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarDeclList1!=null) VarDeclList1.traverseBottomUp(visitor);
        if(VarDecl1!=null) VarDecl1.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDeclarations1(\n");

        if(VarDeclList1!=null)
            buffer.append(VarDeclList1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDecl1!=null)
            buffer.append(VarDecl1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarDeclarations1]");
        return buffer.toString();
    }
}
