package rs.ac.bg.etf.pp1;



import org.apache.log4j.Logger;

import java_cup.runtime.Symbol;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;
import rs.etf.pp1.symboltable.structure.SymbolDataStructure;

public class SemanticPass extends VisitorAdaptor {

	int printCallCount = 0;
	public static int varDeclCount = 0;
	Obj currentMethod = null; 
	boolean returnFound = false;
	boolean errorDetected = false;
	public static int nVars=0;
	public static int staticVars=0;
	public static int localVars=0;
	public static int localVars1=0;
	public static int localVars2=0;
	public static int fp=1;
	Struct t=new Struct(Struct.Int);
	String t1;
	SyntaxNode[] st=new SyntaxNode[100];
	String[] st1=new String[100];
	int k=0;
	
	Logger log = Logger.getLogger(getClass());

	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}
	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}	
	public void visit(GLConst gLConst){	
		Obj typeNode = Tab.find(gLConst.getType().getTypeName());
		int t1=gLConst.getType().struct.getKind();
		if (t1==1) {
			report_info("Deklarisana globalna konstanta "+gLConst.getType().getTypeName()+" "+ gLConst.getVarName()  , gLConst);
			Obj varNode = Tab.insert(Obj.Con, gLConst.getVarName(), gLConst.getType().struct);
			varNode.setLevel(0);
			varNode.setAdr(gLConst.getFac());
			varDeclCount++;
		} else {report_error("Greska na liniji " + gLConst.getLine() + " : " + "nekompatibilni tipovi u dodeli vrednosti! ", null);

		}
		
	}	
	public void visit(GlN gln){
		t=gln.getType().struct;
		t1=gln.getType().getTypeName();
		for (int i = 0; i < k; i++) {
			if (gln.getType().getTypeName().equals("bool")) {
				report_info("Deklarisana globalna promenljiva "+t1+" "+ st1[i], st[i]);
				Obj varNode = Tab.insert(Obj.Var, st1[i], t);
				varNode.setAdr(staticVars);
				staticVars++;
			} else {
				report_info("Deklarisana globalna promenljiva "+t1+" "+ st1[i], st[i]);
				Obj varNode = Tab.insert(Obj.Var, st1[i], t);
				varNode.setAdr(staticVars);
				staticVars++;
				
				
			}
		}
	}	
    public void visit(GlN1 gln){
    	varDeclCount++;
		report_info("Deklarisan lokalna promenljiva "+gln.getType().getTypeName()+" "+ gln.getVarName(), gln);
		Obj varNode = Tab.insert(Obj.Var, gln.getVarName(), gln.getType().struct);
		varNode.setFpPos(fp);
		varNode.setAdr(localVars);
		localVars++;
		localVars2++;
		fp++;
	}
	public void visit(GlA gla){
		k=0;
		varDeclCount++;
		st[k]=gla;
		st1[k]=gla.getVarName();
		k++;
	}	
	public void visit(Gl gl){
		varDeclCount++;
		st[k]=gl;
		st1[k]=gl.getVarName();
		k++;
    }	
	public void visit(ArrGl arrGl){
		varDeclCount++;
		report_info("Deklarisan globalni niz "+arrGl.getType().getTypeName()+" "+ arrGl.getVarName(), arrGl);
		Obj varNode = Tab.insert(Obj.Var, arrGl.getVarName(), new Struct(Struct.Array,arrGl.getType().struct));
		varNode.setAdr(staticVars);
		staticVars++;
	}	
	public void visit(Act act){
		varDeclCount++;
		report_info("Deklarisan formalni argument funkcije "+act.getType().getTypeName()+" "+ act.getName(), act);
		Obj varNode = Tab.insert(Obj.Var, act.getName(), act.getType().struct);
		varNode.setFpPos(fp);
		varNode.setAdr(localVars);
		localVars++;
		localVars1++;
		fp++;
	}	
    public void visit(PrintStmt print) {
    	int z=print.getExpr().struct.getKind();
    	if (z==3) {
    		z=print.getExpr().struct.getElemType().getKind();
		}
    	if (z!=1 && z!=2) {
    		report_error("Semanticka greska na liniji " + print.getLine() + " : " + "operand instrukcije PRINT mora biti int ili char tipa! ", null);
		}
		printCallCount++;
	}    
    public void visit(ProgName progName){
    	progName.obj = Tab.insert(Obj.Prog, progName.getProgName(), Tab.noType);
    	Tab.openScope();
    }    
    public void visit(Program program){
    	nVars += Tab.currentScope.getnVars();
    	Tab.chainLocalSymbols(program.getProgName().obj);
    	Tab.closeScope();
    }   
    public void visit(Type type){
    	Obj typeNode = Tab.find(type.getTypeName());
    	if(typeNode == Tab.noObj){
    		String s1=type.getTypeName();
    		String s2="set";
    		String s3="bool";
    		String s4="void";
    		if (s1.compareTo(s3)==0) {
    			type.struct = Tab.intType;
			}else if (s1.compareTo(s2)==0) {
    			type.struct = new Struct(3, new Struct(Struct.Int));
			}else if (s1.compareTo(s4)==0) {
    			type.struct = new Struct(Struct.None);
			} else {
				report_error("Nije pronadjen tip " + type.getTypeName().strip() + " u tabeli simbola! ", null);
				type.struct = Tab.noType;
			}
    	}else{
    		if(Obj.Type == typeNode.getKind()){
    			type.struct = typeNode.getType();
    		}else{
    			report_error("Greska: Ime " + type.getTypeName() + " ne predstavlja tip!", type);
    			type.struct = Tab.noType;
    		}
    	}
    }  
    public void visit(MethodTypeName methodTypeName){
    	currentMethod = Tab.insert(Obj.Meth, methodTypeName.getMethName(), methodTypeName.getType().struct);
    	methodTypeName.obj = currentMethod;
    	currentMethod.setAdr(Code.pc);
    	Tab.openScope();
    	currentMethod.setLevel(currentMethod.getLevel() + 1);
    	localVars=0;
    	localVars1=0;
    	localVars2=0;
    	fp=1;
    	
		report_info("Obradjuje se funkcija " + methodTypeName.getMethName(), methodTypeName);
    }    
    public void visit(MethodDecl methodDecl){
    	if(!returnFound && currentMethod.getType().getKind() != 0){
			report_error("Semanticka greska na liniji " + methodDecl.getLine() + ": funkcija " + currentMethod.getName() + " nema return iskaz!", null);
    	}
    	currentMethod.setAdr(localVars2); 
    	currentMethod.setLevel(localVars1); 
    	Tab.chainLocalSymbols(currentMethod);
    	Tab.closeScope();
    	
    	returnFound = false;
    	currentMethod = null;
    }    
    public void visit(Designator designator){
    	Obj obj = Tab.find(designator.getName());
    	Struct z=designator.getDesigAddPos().struct;
    	if(obj == Tab.noObj){
			report_error("Greska na liniji " + designator.getLine()+ " : ime "+designator.getName()+" nije deklarisano! ", null);
    	}
    	designator.obj = obj;
    }    
    public void visit(FuncCall funcCall){
    	Obj func = funcCall.getDesignator().obj;
    	if(Obj.Meth == func.getKind()){
    		if (func.getType()==Tab.noType) {
    			report_info("Semanticka greska " + func.getName() + " se ne moze koristit jer nema povratnu vrednost", funcCall);
			} else {
				report_info("Pronadjen poziv funkcije " + func.getName() + " na liniji " + funcCall.getLine(), null);
				funcCall.struct = func.getType();
			}
    	}else{
			report_error("Greska na liniji " + funcCall.getLine()+" : ime " + func.getName() + " nije funkcija!", null);
			funcCall.struct = Tab.noType;
    	}
    }       
    public void visit(ProcCall funcCall){
    	Obj func = funcCall.getDesignator().obj;
    	if(Obj.Meth == func.getKind()){
			report_info("Pronadjen poziv funkcije " + func.getName() + " na liniji " + funcCall.getLine(), null);
			funcCall.struct = func.getType();
    	}else{
			report_error("Greska na liniji " + funcCall.getLine()+" : ime " + func.getName() + " nije funkcija!", null);
			funcCall.struct = Tab.noType;
    	}
    }   
    public void visit(ProcCall1 funcCall){
    	int z=funcCall.getExpr().struct.getKind();
    	if(z!=1){
			report_error("Greska na liniji " + funcCall.getLine() + " : element mora biti tipa int ! ", null);
    	}
    }   
    public void visit(ProcCall2 funcCall){
    	int z=funcCall.getDesignator1().obj.getType().getKind();
    	if(z!=3){
			report_error("Greska na liniji " + funcCall.getLine() + " : niz mora biti tipa int ! ", null);
    	}
    }   
    public void visit(TermE term){
    	term.struct = term.getFactor().struct;
    }    
    public void visit(TermExpr termExpr){
    	termExpr.struct = termExpr.getTerm().struct;
    }    
    public void visit(MinusTermExpr termExpr){
    	termExpr.struct = termExpr.getTerm().struct;
    }    
    public void visit(EcCall ecCall){
    	ecCall.struct = ecCall.getExpr().struct;
    }    
    public void visit(AddExpr addExpr){
    	Struct te = addExpr.getExpr().struct;
    	Struct t = addExpr.getTerm().struct;
    	int z=addExpr.getExpr().struct.getKind();
    	int z1= addExpr.getTerm().struct.getKind();
    	if (z==3) {
			z=addExpr.getExpr().struct.getElemType().getKind();
		}
    	if (z1==3) {
			z1=addExpr.getTerm().struct.getElemType().getKind();
		}
    	if(z==z1 && z == 1){
    		addExpr.struct = te;
    	}else{
			report_error("Greska na liniji "+ addExpr.getLine()+" : nekompatibilni tipovi u izrazu za sabiranje."+z+""+z1, null);
			addExpr.struct = Tab.noType;
    	}
    }    
    public void visit(TermList termList){
    	Struct te = termList.getFactor().struct;
    	Struct t = termList.getTerm().struct;
    	int z=termList.getFactor().struct.getKind();
    	int z1= termList.getTerm().struct.getKind();
    	if (z==3) {
			z=termList.getFactor().struct.getElemType().getKind();
		}
    	if (z1==3) {
			z1=termList.getTerm().struct.getElemType().getKind();
		}
    	if(z==z1 && z==1){
    		termList.struct = te;
    	}else{
    		String str="mnozenje";
    		
			report_error("Greska na liniji "+ termList.getLine()+" : nekompatibilni tipovi u izrazu za " + str +".", null);
			termList.struct = Tab.noType;
    	}
    }    
    public void visit(Const cnst){
    	cnst.struct = Tab.intType;
    }    
    public void visit(BoolCon cnst){
    	cnst.struct = Tab.intType;
    }    
    public void visit(CharCon cnst){
    	cnst.struct = Tab.charType;
    }    
    public void visit(NewSt newSt){
    	Struct t1 = newSt.getType().struct;
    	Struct t2 = newSt.getExpr().struct;
    	if(t2 == Tab.intType){
    		newSt.struct=t1;
    	}else{
			report_error("Greska na liniji "+ newSt.getLine()+" : tip mora biti int.", null);
			newSt.struct = Tab.noType;
    	}
    }   
    public void visit(Var var){
    	var.struct = var.getDesignator().obj.getType();
    }    
    public void visit(Var1 var){
    	int t1=var.getDesignator().obj.getType().getKind();
    	int t2=0;
    	if (t1==3) {
    		t2=var.getDesignator().obj.getType().getElemType().getKind();
		}
    	int t3=var.getDesignator1().obj.getType().getKind();
    	int t4=0;
    	if (t3==3) {
    		t4=var.getDesignator1().obj.getType().getElemType().getKind();
		}
    	if (t1!=3 || t2!=1 || t3!=3 || t4!=1) {
    		report_error("Greska na liniji " + var.getLine() + " : elementi moraju biti skupovi" , null);
		}   	
    }  
    public void visit(ReturnExpr returnExpr){
    	returnFound = true;
    	Struct currMethType = currentMethod.getType();
    	if(currMethType.getKind()!=returnExpr.getExpr().struct.getKind()){
			report_error("Greska na liniji " + returnExpr.getLine() + " : " + "tip izraza u return naredbi ne slaze se sa tipom povratne vrednosti funkcije " + currentMethod.getName(), null);
    	}
    }    
    public void visit(Assignment assignment){
    	Obj obj = Tab.find(assignment.getDesignator().getName());
    	Struct st=assignment.getDesignator().obj.getType();
    	int z=assignment.getDesignator().obj.getType().getKind();
    	int z1=assignment.getExpr().struct.getKind();
    	if (z==3) {
			z=assignment.getDesignator().obj.getType().getElemType().getKind();
		}
    	if (z1==3) {
			z1=assignment.getExpr().struct.getElemType().getKind();
		}
    	
    	if(obj != Tab.noObj){
    		if(z!=z1) {
        		report_error("Greska na liniji " + assignment.getLine() + " : " + "nekompatibilni tipovi u dodeli vrednosti! ", null);
        	}else if(assignment.getDesignator().obj.getKind()==Obj.Con){
        		report_error("Greska na liniji " + assignment.getLine() + " : " + "nije dozvoljeno dodeljivati konstantnoj vrednosti! ", null);
        	}
    	} 
    	
    }   
    public void visit(Inc inc){
    	Obj obj = Tab.find(inc.getDesignator().getName());
    	if(obj != Tab.noObj){
    		if(!inc.getDesignator().obj.getType().assignableTo(Tab.intType)) {
        		report_error("Greska na liniji " + inc.getLine() + " : " + "tip nije intType! ", null);
        	} else if(inc.getDesignator().obj.getKind()==Obj.Con){
        		report_error("Greska na liniji " + inc.getLine() + " : " + "nije dozvoljeno inkrementirati konstantnu vrednosti! ", null);
        	}
    	}
    }   
    public void visit(Dec dec){
    	Obj obj = Tab.find(dec.getDesignator().getName());
    	if(obj != Tab.noObj){
    		if(!dec.getDesignator().obj.getType().assignableTo(Tab.intType)) {
        		report_error("Greska na liniji " + dec.getLine() + " : " + "tip nije intType! ", null);
        	} else if(dec.getDesignator().obj.getKind()==Obj.Con){
        		report_error("Greska na liniji " + dec.getLine() + " : " + "nije dozvoljeno dekrementirati konstantnu vrednosti! ", null);
        	}
    	}	
    }   
    public boolean passed(){
    	return !errorDetected;
    }   
    public void visit(DesigPos desig){
    	if (desig.getExpr().struct.getKind()==3) {
    		
    		if(desig.getExpr().struct.getElemType().getKind()!=1) {
	    		report_error("Greska na liniji " + desig.getLine() + " : " + "tip mora biti int! ", null);
	    	} else {}
		} else {
			 if(!desig.getExpr().struct.assignableTo(Tab.intType)) {
		    		report_error("Greska na liniji " + desig.getLine() + " : " + "tip mora biti int! ", null);
		    	}
		}
    	desig.struct=new Struct(3,new Struct(1));
    }  
    public void visit(NoDesigPos desig){
    	desig.struct=new Struct(Struct.None);
    }   
    public void visit(DesigMap desig){
    	desig.struct=new Struct(desig.getDesignator().obj.getType().getKind());
    }
}
