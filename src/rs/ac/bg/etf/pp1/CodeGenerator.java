package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import rs.ac.bg.etf.pp1.CounterVisitor.FormParamCounter;
import rs.ac.bg.etf.pp1.CounterVisitor.VarCounter;
import rs.ac.bg.etf.pp1.ast.ActualParam;
import rs.ac.bg.etf.pp1.ast.ActualParams;
import rs.ac.bg.etf.pp1.ast.Actuals;
import rs.ac.bg.etf.pp1.ast.AddExpr;
import rs.ac.bg.etf.pp1.ast.Assignment;
import rs.ac.bg.etf.pp1.ast.BoolCon;
import rs.ac.bg.etf.pp1.ast.Br;
import rs.ac.bg.etf.pp1.ast.CharCon;
import rs.ac.bg.etf.pp1.ast.Cond;
import rs.ac.bg.etf.pp1.ast.CondAdd;
import rs.ac.bg.etf.pp1.ast.CondF;
import rs.ac.bg.etf.pp1.ast.CondFact;
import rs.ac.bg.etf.pp1.ast.CondOr;
import rs.ac.bg.etf.pp1.ast.CondT;
import rs.ac.bg.etf.pp1.ast.CondTAdd;
import rs.ac.bg.etf.pp1.ast.CondTerm;
import rs.ac.bg.etf.pp1.ast.Designator;
import rs.ac.bg.etf.pp1.ast.Di;
import rs.ac.bg.etf.pp1.ast.DoWh;
import rs.ac.bg.etf.pp1.ast.DoWhile;
import rs.ac.bg.etf.pp1.ast.Eqr;
import rs.ac.bg.etf.pp1.ast.Expr;
import rs.ac.bg.etf.pp1.ast.Factor;
import rs.ac.bg.etf.pp1.ast.FuncCall;
import rs.ac.bg.etf.pp1.ast.Gl;
import rs.ac.bg.etf.pp1.ast.GlA;
import rs.ac.bg.etf.pp1.ast.GlN;
import rs.ac.bg.etf.pp1.ast.GreEqR;
import rs.ac.bg.etf.pp1.ast.GreR;
import rs.ac.bg.etf.pp1.ast.Inc;
import rs.ac.bg.etf.pp1.ast.LessEqR;
import rs.ac.bg.etf.pp1.ast.LessR;
import rs.ac.bg.etf.pp1.ast.MatchedStatement;
import rs.ac.bg.etf.pp1.ast.MatchedStmt;
import rs.ac.bg.etf.pp1.ast.MethodDecl;
import rs.ac.bg.etf.pp1.ast.MethodTypeName;
import rs.ac.bg.etf.pp1.ast.Min;
import rs.ac.bg.etf.pp1.ast.MinusTermExpr;
import rs.ac.bg.etf.pp1.ast.Mo;
import rs.ac.bg.etf.pp1.ast.Mu;
import rs.ac.bg.etf.pp1.ast.NewSt;
import rs.ac.bg.etf.pp1.ast.NoCond;
import rs.ac.bg.etf.pp1.ast.NoDesigPos;
import rs.ac.bg.etf.pp1.ast.NoEqR;
import rs.ac.bg.etf.pp1.ast.Pl;
import rs.ac.bg.etf.pp1.ast.PrintOrdStm;
import rs.ac.bg.etf.pp1.ast.PrintStmt;
import rs.ac.bg.etf.pp1.ast.ProcCall;
import rs.ac.bg.etf.pp1.ast.ProcCall1;
import rs.ac.bg.etf.pp1.ast.ProcCall2;
import rs.ac.bg.etf.pp1.ast.Program;
import rs.ac.bg.etf.pp1.ast.ReadStmt;
import rs.ac.bg.etf.pp1.ast.ReturnExpr;
import rs.ac.bg.etf.pp1.ast.ReturnNoExpr;
import rs.ac.bg.etf.pp1.ast.SyntaxNode;
import rs.ac.bg.etf.pp1.ast.Term;
import rs.ac.bg.etf.pp1.ast.TermE;
import rs.ac.bg.etf.pp1.ast.TermExpr;
import rs.ac.bg.etf.pp1.ast.TermList;
import rs.ac.bg.etf.pp1.ast.UnmatchedIf;
import rs.ac.bg.etf.pp1.ast.UnmatchedIfElse;
import rs.ac.bg.etf.pp1.ast.UnmatchedStmt;
import rs.ac.bg.etf.pp1.ast.Var;
import rs.ac.bg.etf.pp1.ast.Var1;
import rs.ac.bg.etf.pp1.ast.VisitorAdaptor;
import rs.ac.bg.etf.pp1.ast.WCond;
import rs.ac.bg.etf.pp1.ast.Const;
import rs.ac.bg.etf.pp1.ast.Cont;
import rs.ac.bg.etf.pp1.ast.Dec;
import rs.ac.bg.etf.pp1.ast.DesigAddPos;
import rs.ac.bg.etf.pp1.ast.DesigMap;
import rs.ac.bg.etf.pp1.ast.DesigPos;
import rs.ac.bg.etf.pp1.ast.DesigStmt;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

	private int mainPc;
	public int t=0;
	public Struct t1=new Struct(Struct.Int);
	public String t2;
	public SyntaxNode[] st=new SyntaxNode[100];
	public String[] st1=new String[100];
	public int k=0;
	Logger log = Logger.getLogger(getClass());
	int jumpOverElseAdr = -1;
	int unmatchedIfJump = -1;
	int matchedIfJump = -1;
	int continueJump = -1;
	int breakJump = -1;
	int loop = -1;
	public int sk=0;
	int outOfLoop = -1;
	int condCount=0;
	int fix=0;
	int act=0;
	int fp1=5;
	private static List<Integer> numbers = new ArrayList<>();
    private static int currentIndex = 0;
    private static boolean fileReaderInitialized = false;

    private static void initFileReader() {
        if (fileReaderInitialized) return; 
        try {
            BufferedReader br = new BufferedReader(new FileReader("input.txt"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) numbers.add(Integer.parseInt(line));
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException("Greska pri citanju fajla: " + e.getMessage());
        }

        currentIndex = 0;
        fileReaderInitialized = true;
    }
    private static int readFromFile() {
        if (currentIndex >= numbers.size()) {
            throw new RuntimeException("Nema vise brojeva u fajlu za citanje");
        }
        int val = numbers.get(currentIndex);
        currentIndex++;
        return val;
    }
	
	public int getMainPc(){
		return mainPc;
	}
	public void visit(Program program){
    	SemanticPass.nVars += Tab.currentScope.getnVars();
    }
	public void visit(PrintStmt printStmt){ 
		String st="";
		Struct typ=printStmt.getExpr().struct;
		int e=0;
		 Expr expr = printStmt.getExpr();
		    if (expr instanceof TermExpr) {
		        TermExpr te = (TermExpr) expr;
		        if (te.getTerm() instanceof TermE) {
		            TermE termE = (TermE) te.getTerm();
		            if (termE.getFactor() instanceof Var) {
		                Var var = (Var) termE.getFactor();
		                if (var.getDesignator() instanceof Designator) {
		                	Designator dd=(Designator)var.getDesignator();
		                	st=dd.getName();
		                	if (dd.getName().equals("eol")) {
								Code.loadConst(10);
								Code.loadConst(1);
								Code.put(Code.bprint); 
								e=3;
							}
		                	if (dd.getDesigAddPos() instanceof DesigPos) {
		                		if (typ.getKind() == Struct.Array && typ.getElemType().getKind()==Struct.Int) {
		            		        e=1;
		            		    } else if(typ.getKind() == Struct.Array && typ.getElemType().getKind()==Struct.Char) {
		            		        e=2;
		            		    }
							}
		                    
		                }
		            }
		        }
		    }
		 
		 if (typ.getKind() == Struct.Int || (e==1 && typ.getKind()==Struct.Array)) {
		        Code.loadConst(5);
		        Code.put(Code.print);
		 } else if((typ.getKind() == Struct.Char || (e==2 && typ.getKind()==Struct.Array)) && e!=3) {
		        Code.loadConst(1);
		        Code.put(Code.bprint);
		 }  else if(typ.getKind() == Struct.Int) {
		        Code.loadConst(5);
		        Code.put(Code.print);
		}
		if (printStmt.getParent().getClass()==MatchedStatement.class) {
	        	
				if (sk==0) {
					sk++;
					Code.putJump(0);             
					jumpOverElseAdr = Code.pc - 2; 
					Code.fixup(matchedIfJump); 
					matchedIfJump = -1;
				} else if (sk==1) {
					sk=0;
					Code.fixup(jumpOverElseAdr);
					jumpOverElseAdr = -1;
				}
		}
		if (printStmt.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}	
	public void visit(PrintOrdStm pr){
		Code.loadConst(5);
        Code.put(Code.print);
        t=0;
        if (pr.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(matchedIfJump); 
				matchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		}
        if (pr.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}	
	public void visit(Const cnst){
		Obj con = Tab.insert(Obj.Con, "$", cnst.struct);
		con.setLevel(0);
		con.setAdr(cnst.getN1());
		Code.load(con);
	}	
	public void visit(CharCon cnst){
		Obj con = Tab.insert(Obj.Con, "$",Tab.charType);
		con.setLevel(0);
		char c = cnst.getC1().charAt(1); 
		con.setAdr((int)c);
		Code.load(con);
	}	
	public void visit(BoolCon cnst){
		Obj con = Tab.insert(Obj.Con, "$",Tab.intType);
		con.setLevel(0);
		int val = cnst.getB1().equalsIgnoreCase("true") ? 1 : 0;
	    con.setAdr(val);
		Code.load(con);
	}	
    public void visit(MethodTypeName methodTypeName){
		
		if("main".equalsIgnoreCase(methodTypeName.getMethName())){
			
			mainPc = Code.pc;
		}
		methodTypeName.obj.setAdr(Code.pc);
		SyntaxNode methodNode = methodTypeName.getParent();
	
		VarCounter varCnt = new VarCounter();
		methodNode.traverseTopDown(varCnt);
		
		FormParamCounter fpCnt = new FormParamCounter();
		methodNode.traverseTopDown(fpCnt);
		
		methodTypeName.obj.setLevel(fpCnt.getCount() + varCnt.getCount());
		
		Code.put(Code.enter);
		Code.put(fpCnt.getCount());
		Code.put(fpCnt.getCount() + varCnt.getCount());
		
	}	
	public void visit(MethodDecl methodDecl){
		
		Code.put(Code.exit);
		Code.put(Code.return_);
		if ("main".equalsIgnoreCase(methodDecl.getMethodTypeName().getMethName())) {
	        Code.mainPc = mainPc;
	    }
	
	}	
	public void visit(Assignment assignment){
		Designator des = assignment.getDesignator();
		Expr ex=assignment.getExpr();
		if (ex instanceof TermExpr) {
			Term tt=((TermExpr) ex).getTerm();
			if (tt instanceof TermE) {
				Factor fc=((TermE) tt).getFactor();
				if (fc instanceof NewSt) {
					Obj ii=Tab.find(des.getName()+"_i");
					if (ii!=Tab.noObj) {
						Code.loadConst(0);
						Code.store(ii);
					}
				}
			}
		}
        t=0;
	    DesigAddPos dap= des.getDesigAddPos();
	    if (dap instanceof DesigPos) { 
	        Code.put(Code.astore);
	    } else {
	    	
	        Code.store(des.obj);
	    }
	}	
	public void visit(Designator designator){
		SyntaxNode parent = designator.getParent();
		Obj obj = designator.obj;
		if (designator.getParent() instanceof FuncCall) {
			act=0;
			
		}
		if (designator.getDesigAddPos() instanceof NoDesigPos && obj.getType().getKind()==3) {
			
			if (parent instanceof Factor) {
		        SyntaxNode p2 = parent.getParent();           
		        if (p2 instanceof TermE) {
		            SyntaxNode p3 = p2.getParent();        
		            if (p3 instanceof TermExpr) {
		                SyntaxNode p4 = p3.getParent();   
		                if (p4 instanceof PrintStmt) {
		                	Obj j = Tab.find("j");
		       			 if (j == Tab.noObj) {
		       			     j = Tab.insert(Obj.Var, "j", Tab.intType);
		       			     j.setAdr(SemanticPass.staticVars);
		       			     SemanticPass.staticVars++;
		       			     j.setLevel(0);
		       			 }
		       			 Obj len = Tab.find(obj.getName()+"_i");		       			
		       			 Code.loadConst(0);
		       			 Code.store(j);
		       			 int loopStart = Code.pc;

		       			    if (len == Tab.noObj) {
		       			    	Code.load(obj);
		       			    	Code.put(Code.arraylength);
		       				 } else {
		       					Code.load(len);
		       				}
		       			    Code.load(j);

		       			    Code.putFalseJump(Code.gt, 0);
		       			    int jumpOutAdr = Code.pc - 2;

		       			    Code.load(obj);
		       			    Code.load(j);
		       			    Code.put(Code.aload);
		       			    Code.loadConst(5);
		       		        Code.put(Code.print);

		       			    Code.load(j);
		       			    Code.loadConst(1);
		       			    Code.put(Code.add);
		       			    Code.store(j); 

		       			    Code.putJump(loopStart);

		       			    Code.fixup(jumpOutAdr);
		                }
		            }
		        }
		    }
		}
		
		if(designator.getDesigAddPos().getClass() != DesigMap.class && designator.getParent().getClass() != DesigMap.class && designator.getParent().getClass() != ReadStmt.class && Var1.class != parent.getClass() && Assignment.class != parent.getClass() && FuncCall.class != parent.getClass() && ProcCall.class != parent.getClass() && ProcCall1.class!=parent.getClass() && ProcCall2.class!=parent.getClass()){
			 if (designator.getDesigAddPos() instanceof DesigPos) {
				 t++;
				 if (t<3) {
						Code.put(Code.pop);
				 } 
				 Code.load(obj); 
				 DesigPos dp=(DesigPos)designator.getDesigAddPos();
				 
				if (dp.getExpr() instanceof AddExpr ) {
					designator.getDesigAddPos().traverseBottomUp(this);
				} else {
					if (dp.getExpr() instanceof TermExpr) {
						TermExpr tex=(TermExpr)dp.getExpr();
						if (tex.getTerm() instanceof TermList) {
							designator.getDesigAddPos().traverseBottomUp(this);
						} else {designator.getDesigAddPos().traverseTopDown(this);}
					}
				}
				if (designator.getParent().getClass()!=ReadStmt.class) {
					Code.put(Code.aload); 
				}
		          
		    } else {
		    	if (obj.getKind() == Obj.Con) {
			        Code.loadConst(obj.getAdr());
			    } else {
			    	if (designator.getParent().getClass() != ReadStmt.class) {
			    		Code.load(obj);
					}
			        
			    }
		    }
		}
		if (Assignment.class == parent.getClass() || designator.getParent().getClass() == ReadStmt.class) {
			
			if (designator.getDesigAddPos() instanceof DesigPos) {
				
				t++;
				if (t<3) {
					Code.put(Code.pop);
				} 
				Code.load(obj); 
				DesigPos dp=(DesigPos)designator.getDesigAddPos();
				if (dp.getExpr() instanceof AddExpr ) {
					designator.getDesigAddPos().traverseBottomUp(this);
				} else {
					designator.getDesigAddPos().traverseTopDown(this);
				}	
				if (t>=3) {
					Code.put(Code.pop);
				}
				t=0;
		    }
		}
	}
	public void visit(Inc inc){
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(inc.getDesignator().obj);
	}	
	public void visit(Dec dec){
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(dec.getDesignator().obj);
	}	
	public void visit(FuncCall funcCall){
		Obj functionObj = funcCall.getDesignator().obj;
		int offset = functionObj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
	}	
	public void visit(ActualParam funcCall){
		t=0;
	}
	public void visit(ActualParams funcCall){
		t=0;
	}
	public void visit(ProcCall procCall){
		Obj functionObj = procCall.getDesignator().obj;
		int offset = functionObj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
		if(procCall.getDesignator().obj.getType() != Tab.noType){
			Code.put(Code.pop);
		}
		if (procCall.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump);
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		}
        if (procCall.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}	
	public void visit(ReturnExpr returnExpr){
		Code.put(Code.exit);
		Code.put(Code.return_);
		if (returnExpr.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
			}
		}
        if (returnExpr.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}	
	public void visit(ReturnNoExpr returnNoExpr){
		Code.put(Code.exit);
		Code.put(Code.return_);
		if (returnNoExpr.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump);
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		}
        if (returnNoExpr.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}	
	public void visit(MinusTermExpr minus){
		Code.put(Code.neg);
		
	}	
	public void visit(AddExpr addExpr){
		if (addExpr.getAddop().getClass()==Pl.class) {
			Code.put(Code.add);
		} else if (addExpr.getAddop().getClass()==Min.class) {
			Code.put(Code.sub);
		}
	}	
	public void visit(TermList term){
		
		if (term.getMulop().getClass()==Di.class) {
			Code.put(Code.div);
		} else if (term.getMulop().getClass()==Mu.class) {
			Code.put(Code.mul);
		} else if (term.getMulop().getClass()==Mo.class) {
			Code.put(Code.rem);
		}
	}	
	public void visit(NewSt newSt){
		if (newSt.getType().struct == Tab.charType) {
	        Code.put(Code.newarray);
	        Code.put(0); 
	    } else {
	        Code.put(Code.newarray);
	        Code.put(1); 
	    }
	}	
	/*public void visit(ReadStmt rd) {
		Obj obj = rd.getDesignator().obj;
	    if (obj.getType() == Tab.charType) {
	        Code.put(Code.bread);  
	    } else if (obj.getType() == Tab.intType) {
	        Code.put(Code.read); 
	    } else if (obj.getType().getKind() == Struct.Array && obj.getType().getElemType().getKind() == Struct.Char ) {
	        Code.put(Code.read); 
	    } else if (obj.getType().getKind() == Struct.Array && obj.getType().getElemType().getKind() == Struct.Int ) {
	        Code.put(Code.read); 
	    }
	    if (obj.getType().getKind()==Struct.Array) {
			Code.put(Code.astore);
		} else {Code.store(obj);}
	    
	    if (rd.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
			}
		}
        if (rd.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}*/
	public void visit(ReadStmt rd) {
		initFileReader();
        int val = readFromFile();
        Obj obj=rd.getDesignator().obj;
        Code.loadConst(val);
        if (obj.getType().getKind()==Struct.Array) {
			Code.put(Code.astore);
		} else {Code.store(obj);}
	    if (rd.getParent().getClass()==MatchedStatement.class) {
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
			}
		}
        if (rd.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}
	public void visit(GlN gln) {
        t2 = gln.getType().getTypeName();
        for (int i = 0; i < k; i++) {
            String name = st1[i];
            if (t2.equals("set")) {
               String auxName = name + "_i";
               Obj aux=Tab.insert(Obj.Var, auxName, Tab.intType);
        	   aux.setAdr(SemanticPass.staticVars);
        	   SemanticPass.varDeclCount++;
               SemanticPass.staticVars++;
               Code.loadConst(0);
               Code.store(aux);
            }
        }
    }	
    public void visit(GlA gla){
	    k=0;
	    st[k]=gla;
	    st1[k]=gla.getVarName();
	    k++;
    }
    public void visit(Gl gl){
	   st[k]=gl;
	   st1[k]=gl.getVarName();
	   k++;
    }
    public void visit(ProcCall2 procCall2) {
		Obj setObj = procCall2.getDesignator().obj;
	    Obj arrObj = procCall2.getDesignator1().obj;

	    String counterName = procCall2.getDesignator().obj.getName() + "_i";
	    Obj val = Tab.find(counterName);
	    Obj j=Tab.find("j");
	    if (j==Tab.noObj) {j=Tab.insert(Obj.Var, "j", Tab.intType);j.setLevel(0);j.setAdr(SemanticPass.staticVars);SemanticPass.staticVars++;SemanticPass.varDeclCount++;}
	    Code.loadConst(0);
	    Code.store(j);
	    Obj i=Tab.find("i");
	    if (i==Tab.noObj) {i=Tab.insert(Obj.Var, "i", Tab.intType);i.setLevel(0);i.setAdr(SemanticPass.staticVars);SemanticPass.staticVars++;SemanticPass.varDeclCount++;}
	    Code.loadConst(0);
	    Code.store(i);
		Obj found = Tab.find("found");
	    if (found == Tab.noObj) {found = Tab.insert(Obj.Var, "found", Tab.intType);found.setAdr(SemanticPass.staticVars);found.setLevel(0);SemanticPass.varDeclCount++;SemanticPass.staticVars++;}
	    Code.loadConst(0);
	    Code.store(found);
	    Obj cand = Tab.find("cand");
		if (cand == Tab.noObj) {cand = Tab.insert(Obj.Var, "cand", Tab.intType);  cand.setAdr(SemanticPass.staticVars);  cand.setLevel(0); SemanticPass.varDeclCount++;SemanticPass.staticVars++;}
	    
		int loopStart = Code.pc;

	    Code.load(arrObj);
	    Code.put(Code.arraylength);
	    Code.load(i);
	    Code.putFalseJump(Code.gt, 0);
	    int jumpOutAdr = Code.pc - 2;
 
	    Code.load(arrObj);
	    Code.load(i);
	    Code.put(Code.aload);
	    Code.store(cand);
	   
	    Code.loadConst(0);
	    Code.store(j);
	    Code.loadConst(0);
	    Code.store(found);
	    
	    int whileStart = Code.pc;
	    Code.load(j);
	    Code.load(val);
	    Code.putFalseJump(Code.lt, 0); 
	    int whileExitFix = Code.pc - 2;
	    
	    Code.load(setObj);
	    Code.load(j);
	    Code.put(Code.aload);   
	    Code.load(cand);        
	    Code.putFalseJump(Code.eq, 0); 
	    int skipSetFoundFix = Code.pc - 2;

	    Code.loadConst(1);
	    Code.store(found);

	    Code.fixup(skipSetFoundFix);
	
	    Code.load(j);
	    Code.loadConst(1);
	    Code.put(Code.add);
	    Code.store(j);

	    Code.putJump(whileStart);
	    Code.fixup(whileExitFix);
	   
	    Code.load(found);
	    Code.loadConst(0);
	    Code.putFalseJump(Code.eq, 0); 
	    int skipAddFix = Code.pc - 2;
	    
	    Code.load(setObj);
	    Code.load(val);
	    Code.load(cand);
	    Code.put(Code.astore);

	    Code.load(val);
	    Code.loadConst(1);
	    Code.put(Code.add);
	    Code.store(val); 
	    
	    Code.fixup(skipAddFix);
	    
	    Code.load(i);
	    Code.loadConst(1);
	    Code.put(Code.add);
	    Code.store(i);
	    
	    Code.putJump(loopStart);
	    Code.fixup(jumpOutAdr);
        if (procCall2.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr);
				jumpOverElseAdr = -1;
			}
		}
        if (procCall2.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}
	public void visit(ProcCall1 procCall1) {
		Obj cand = Tab.find("cand");
		if (cand == Tab.noObj) {
		     cand = Tab.insert(Obj.Var, "cand", Tab.intType);
		     cand.setAdr(SemanticPass.staticVars);  
		     cand.setLevel(0);
		     SemanticPass.staticVars++;
		     SemanticPass.varDeclCount++;
		}
		Code.store(cand);
		Obj j = Tab.find("j");
		if (j == Tab.noObj) {
		     j = Tab.insert(Obj.Var, "j", Tab.intType);
		     j.setAdr(SemanticPass.staticVars);  
		     j.setLevel(0);
		     SemanticPass.staticVars++;
		     SemanticPass.varDeclCount++;
		}
		Code.loadConst(0);
		Code.store(j);
		
		Obj found = Tab.find("found");
	    if (found == Tab.noObj) {
	        found = Tab.insert(Obj.Var, "found", Tab.intType);
	        found.setAdr(SemanticPass.staticVars);
	        found.setLevel(0);
	        SemanticPass.staticVars++;
	        SemanticPass.varDeclCount++;
	    }
	    Code.loadConst(0);
	    Code.store(found);
	    String counterName = procCall1.getDesignator().obj.getName() + "_i";
	    Obj val = Tab.find(counterName);
	    Obj desigObj = procCall1.getDesignator().obj;
	   
	    int whileStart = Code.pc;
	    Code.load(j);
	    Code.load(val);
	    Code.putFalseJump(Code.lt, 0); 
	    int whileExitFix = Code.pc - 2;

	  
	    Code.load(desigObj);
	    Code.load(j);
	    Code.put(Code.aload);   
	    Code.load(cand);        
	    Code.putFalseJump(Code.eq, 0); 
	    int skipSetFoundFix = Code.pc - 2;

	    Code.loadConst(1);
	    Code.store(found);

	    Code.fixup(skipSetFoundFix);

	    
	    Code.load(j);
	    Code.loadConst(1);
	    Code.put(Code.add);
	    Code.store(j);

	    Code.putJump(whileStart);
	    Code.fixup(whileExitFix);


	   
	    Code.load(found);
	    Code.loadConst(0);
	    Code.putFalseJump(Code.eq, 0); 
	    int skipAddFix = Code.pc - 2;

	    
	    Code.load(desigObj);
	    Code.load(val);
	    Code.load(cand);
	    Code.put(Code.astore);
	    
	    Code.load(val);
	    Code.loadConst(1);
	    Code.put(Code.add);
	    Code.store(val);

	    Code.fixup(skipAddFix);
        if (procCall1.getParent().getClass()==MatchedStatement.class) {
        	
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		}
        if (procCall1.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}
	public void visit(Var1 var) {
	    	Obj obj = var.getDesignator().obj;
		    Obj obj1 = var.getDesignator1().obj;
		    Obj obj2 = var.getDesignator2().obj;

		    String counterName = var.getDesignator().obj.getName() + "_i";
		    String counterName1 = var.getDesignator1().obj.getName() + "_i";
		    String counterName2 = var.getDesignator2().obj.getName() + "_i";
		    Obj val = Tab.find(counterName);
		    Obj val1 = Tab.find(counterName1);
		    Obj val2 = Tab.find(counterName2);
		    Obj j=Tab.find("j");
		    if (j==Tab.noObj) {j=Tab.insert(Obj.Var, "j", Tab.intType);j.setLevel(0);j.setAdr(SemanticPass.staticVars);SemanticPass.varDeclCount++;}
		    Code.loadConst(0);
		    Code.store(j);
		    Obj i=Tab.find("i");
		    if (i==Tab.noObj) {i=Tab.insert(Obj.Var, "i", Tab.intType);i.setLevel(0);i.setAdr(SemanticPass.staticVars);SemanticPass.varDeclCount++;}
		    Code.loadConst(0);
		    Code.store(i);
			Obj found = Tab.find("found");
		    if (found == Tab.noObj) {found = Tab.insert(Obj.Var, "found", Tab.intType);found.setAdr(SemanticPass.staticVars);found.setLevel(0);SemanticPass.varDeclCount++;}
		    Code.loadConst(0);
		    Code.store(found);
		    Obj cand = Tab.find("cand");
			if (cand == Tab.noObj) {cand = Tab.insert(Obj.Var, "cand", Tab.intType);  cand.setAdr(SemanticPass.staticVars);  cand.setLevel(0); SemanticPass.varDeclCount++;}
		    
		    int loopStart = Code.pc;

		    Code.load(val1);
		    Code.load(val);
		    Code.putFalseJump(Code.gt, 0);
		    int jumpOutAdr = Code.pc - 2;

		    Code.load(obj);
		    Code.load(val);
		    Code.load(obj1);
		    Code.load(val);
		    Code.put(Code.aload);
		    Code.put(Code.astore);

		    Code.load(val);
		    Code.loadConst(1);
		    Code.put(Code.add);
		    Code.store(val); 

		    Code.putJump(loopStart);
		    Code.fixup(jumpOutAdr);
		    
		    
		    int loopStart1 = Code.pc;

		    Code.load(i);
		    Code.load(val2);
		    Code.putFalseJump(Code.lt, 0);
		    int jumpOutAdr1 = Code.pc - 2;
	 
		    Code.load(obj2);
		    Code.load(i);
		    Code.put(Code.aload);
		    Code.store(cand);
		   
		    Code.loadConst(0);
		    Code.store(j);
		    Code.loadConst(0);
		    Code.store(found);
		    
		    int whileStart = Code.pc;
		    Code.load(j);
		    Code.load(val1);
		    Code.putFalseJump(Code.lt, 0); 
		    int whileExitFix = Code.pc - 2;
		    
		    Code.load(obj);
		    Code.load(j);
		    Code.put(Code.aload);   
		    Code.load(cand);        
		    Code.putFalseJump(Code.eq, 0); 
		    int skipSetFoundFix = Code.pc - 2;

		    Code.loadConst(1);
		    Code.store(found);

		    Code.fixup(skipSetFoundFix);
		
		    Code.load(j);
		    Code.loadConst(1);
		    Code.put(Code.add);
		    Code.store(j);

		    Code.putJump(whileStart);
		    Code.fixup(whileExitFix);
		   
		    Code.load(found);
		    Code.loadConst(0);
		    Code.putFalseJump(Code.eq, 0); 
		    int skipAddFix = Code.pc - 2;
		    
		    Code.load(obj);
		    Code.load(val);
		    Code.load(cand);
		    Code.put(Code.astore);

		    Code.load(val);
		    Code.loadConst(1);
		    Code.put(Code.add);
		    Code.store(val); 
		    
		    Code.fixup(skipAddFix);
		    
		    Code.load(i);
		    Code.loadConst(1);
		    Code.put(Code.add);
		    Code.store(i);
		    
		    Code.putJump(loopStart1);
		    Code.fixup(jumpOutAdr1);
	}
	public void visit(CondAdd cond) {
		SyntaxNode parent=cond.getParent();
		int q=0;
		Obj con = Tab.insert(Obj.Var, "con "+condCount, Tab.intType);
		con.setAdr(fp1);
		fp1++;
		condCount++;
		if (parent instanceof CondFact) {
			SyntaxNode p1=parent.getParent();
			if (p1 instanceof CondT) {
				SyntaxNode p2=p1.getParent();
				if (p2 instanceof Cond) {
					SyntaxNode p3=p2.getParent();
					if (p3 instanceof WCond) {q=1;}
					if (p3 instanceof MatchedStatement) {q=2;}
				}
			}
		}
		if (q==1) {
			if (cond.getRelop().getClass()==Eqr.class) {
				Code.putFalseJump(Code.eq, 0);  
				outOfLoop = Code.pc - 2; 
			} else if (cond.getRelop().getClass()==NoEqR.class) {
				Code.putFalseJump(Code.ne, 0);  
				outOfLoop = Code.pc - 2;
			} else if (cond.getRelop().getClass()==LessR.class) {
				Code.putFalseJump(Code.lt, 0);  
				outOfLoop = Code.pc - 2;
			} else if (cond.getRelop().getClass()==GreR.class) {
				Code.putFalseJump(Code.gt, 0);  
				outOfLoop = Code.pc - 2;
			} else if (cond.getRelop().getClass()==LessEqR.class) {
				Code.putFalseJump(Code.le, 0);  
				outOfLoop = Code.pc - 2;
			}else if (cond.getRelop().getClass()==GreEqR.class) {
				Code.putFalseJump(Code.ge, 0);  
				outOfLoop = Code.pc - 2;
			}
		} else if (q==2 || q==0) {
			if (cond.getRelop().getClass()==Eqr.class) {
				Code.putFalseJump(Code.eq, 0);
			} else if (cond.getRelop().getClass()==NoEqR.class) {
				Code.putFalseJump(Code.ne, 0);  
			} else if (cond.getRelop().getClass()==LessR.class) {
				Code.putFalseJump(Code.lt, 0);  
			} else if (cond.getRelop().getClass()==GreR.class) {
				Code.putFalseJump(Code.gt, 0); 
			} else if (cond.getRelop().getClass()==LessEqR.class) {
				Code.putFalseJump(Code.le, 0);  
			}else if (cond.getRelop().getClass()==GreEqR.class) {
				Code.putFalseJump(Code.ge, 0); 
			}
			int jumpAdr = Code.pc - 2;
			Code.loadConst(1);
			Code.putJump(0);
			int skipAdr = Code.pc - 2;
			Code.fixup(jumpAdr);
			Code.loadConst(0);
			Code.fixup(skipAdr);
			Code.store(con);
		    cond.obj=con;
		}
	}
	public void visit(DoWhile gl){
        if (gl.getParent().getClass()==MatchedStatement.class) {
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		 }
         if (gl.getParent().getClass()==UnmatchedIfElse.class) {
        	
			Code.putJump(0);
            jumpOverElseAdr = Code.pc - 2;
            
            Code.fixup(unmatchedIfJump);
            unmatchedIfJump = -1;
	    }
	}
	public void visit(Br gl){
		Code.putJump(0);
		breakJump = Code.pc - 2;
	}
	public void visit(Cont gl){
		Code.putJump(loop);
	}
	public void visit(UnmatchedIf gl){
		
        if (gl.getParent().getClass()==UnmatchedIfElse.class) {
        	Code.fixup(jumpOverElseAdr); 
			jumpOverElseAdr = -1;
	    } else {
	    	Code.fixup(unmatchedIfJump);
			unmatchedIfJump = -1;
	    }
	}
	public void visit(UnmatchedIfElse gl){
        if (gl.getParent().getClass()==UnmatchedIfElse.class) {
        	Code.fixup(jumpOverElseAdr); 
			jumpOverElseAdr = -1;
	    }
	}
	public void visit(DesigStmt gl){
		if (gl.getParent().getClass()==MatchedStatement.class) {
			if (sk==0) {
				sk++;
				Code.putJump(0);             
				jumpOverElseAdr = Code.pc - 2; 
				Code.fixup(unmatchedIfJump); 
				unmatchedIfJump = -1;
			} else if (sk==1) {
				sk=0;
				Code.fixup(jumpOverElseAdr); 
				jumpOverElseAdr = -1;
			}
		 }
         if (gl.getParent().getClass()==UnmatchedIfElse.class) {
 			 Code.putJump(0);
             jumpOverElseAdr = Code.pc - 2;
             
             Code.fixup(unmatchedIfJump);
             unmatchedIfJump = -1;
 	    }
	
	}
	public void visit(DoWh gl){
		loop=Code.pc;
	}
	public void visit(WCond gl){
		Code.putJump(loop);
		Code.fixup(outOfLoop);
		if (breakJump!=-1) {
			Code.fixup(breakJump);
			breakJump=-1;
		}
		
	}	
	public void visit(CondF gl){
		int q=0;
		if (gl.getCondFactAdd() instanceof NoCond && gl.getExpr().struct.getKind()==1) {
			SyntaxNode p1=gl.getParent();
			if (p1 instanceof CondTerm) {
				SyntaxNode p2=p1.getParent();
				if (p2 instanceof Cond) {
					SyntaxNode p3=p2.getParent();
					if (p3 instanceof WCond) {
						q=1;
					}
				}
			}
			Obj con = Tab.insert(Obj.Var, "con", Tab.intType);
			Code.loadConst(1);               
			Code.putFalseJump(Code.eq, 0); 
			int jumpAdr = Code.pc - 2;
			Code.loadConst(1);
			Code.putJump(0);
			int skipAdr = Code.pc - 2;
			Code.fixup(jumpAdr);
			Code.loadConst(0);
			Code.fixup(skipAdr);
			Code.store(con);
			if (q==1) {
				loop=Code.pc-2;
			}
			gl.obj=con;
		} else {gl.obj=gl.getCondFactAdd().obj;}
		
	}
	public void visit(CondOr gl){
		Obj con = Tab.insert(Obj.Var, "con "+condCount, Tab.intType);
		con.setAdr(SemanticPass.localVars);
		SemanticPass.localVars++;
		condCount++;
    	Obj obj1=gl.getCondition().obj;
    	Obj obj2=gl.getCondTerm().obj;
		Code.load(obj1);
		Code.load(obj2);
		Code.put(Code.add);
		Code.loadConst(0);
		Code.putFalseJump(Code.eq, 0);
		int jumpAdr = Code.pc - 2;
		Code.loadConst(0);
		Code.putJump(0);
		int skipAdr = Code.pc - 2;
		Code.fixup(jumpAdr);
		Code.loadConst(1);
		Code.fixup(skipAdr);
		Code.store(con);
		
    	if (gl.getParent() instanceof MatchedStatement) {
    		Code.load(con);
    		Code.loadConst(1);
    		Code.putFalseJump(Code.eq, 0);
		    matchedIfJump = Code.pc - 2;
		} else if (gl.getParent() instanceof UnmatchedIf) {
			Code.load(con);
			Code.loadConst(1);
			Code.putFalseJump(Code.eq, 0);
			unmatchedIfJump = Code.pc - 2;
		} else if (gl.getParent() instanceof UnmatchedIfElse) {
			Code.load(con);
			Code.loadConst(1);
			Code.putFalseJump(Code.eq, 0);
			unmatchedIfJump = Code.pc - 2;
		}
		gl.obj=con;
	}
	public void visit(Cond gl){
    	Obj obj=gl.getCondTerm().obj;
    	if (gl.getParent() instanceof MatchedStatement) {
    		Code.load(obj);
    		Code.loadConst(1);
    		Code.putFalseJump(Code.eq, 0);
		    matchedIfJump = Code.pc - 2;
		} else if (gl.getParent() instanceof UnmatchedIf) {
			Code.load(obj);
			Code.loadConst(1);
			Code.putFalseJump(Code.eq, 0);
			unmatchedIfJump = Code.pc - 2;
		} else if (gl.getParent() instanceof UnmatchedIfElse) {
			Code.load(obj);
			Code.loadConst(1);
			Code.putFalseJump(Code.eq, 0);
			unmatchedIfJump = Code.pc - 2;
		}
    	gl.obj=gl.getCondTerm().obj;
	}
    public void visit(CondTAdd gl){
    	Obj con = Tab.insert(Obj.Var, "con "+condCount, Tab.intType);
    	con.setAdr(SemanticPass.localVars);
    	SemanticPass.localVars++;
    	condCount++;
    	Obj obj1=gl.getCondFact().obj;
    	Obj obj2=gl.getCondTerm().obj;
		Code.load(obj1);
		Code.load(obj2);
		Code.put(Code.mul);
		Code.store(con);
		gl.obj=con;
	}
    public void visit(CondT gl){
		gl.obj=gl.getCondFact().obj;
	}
    public void visit(DesigMap dm){
    	SyntaxNode parent1=dm.getParent();
    	if (parent1 instanceof Designator) {
    		Designator desig=(Designator) parent1;
    		Obj func=desig.obj;
    		Obj arr=dm.getDesignator().obj;
    		Obj j = Tab.find("j");
  			if (j == Tab.noObj) {
  			     j = Tab.insert(Obj.Var, "j", Tab.intType);
  			     j.setAdr(SemanticPass.staticVars);
  			     SemanticPass.staticVars++;
  			     j.setLevel(0);
  			}
  			Obj cand = Tab.find("cand");
  			if (cand == Tab.noObj) {
  			     cand = Tab.insert(Obj.Var, "cand", Tab.intType);
  			     cand.setAdr(SemanticPass.staticVars);  
  			     cand.setLevel(0);
  			     SemanticPass.staticVars++;
  			     SemanticPass.varDeclCount++;
  			}
    		Code.loadConst(0);
  			Code.store(j);
  			Code.loadConst(0);
  			Code.store(cand);
  			int loopStart = Code.pc;
  			Code.load(arr);
			Code.put(Code.arraylength);
  			Code.load(j);

  			Code.putFalseJump(Code.gt, 0);
  			int jumpOutAdr = Code.pc - 2;

  			Code.load(arr);
  			Code.load(j);
  			Code.put(Code.aload);
  			int offset = func.getAdr() - Code.pc;
  			Code.put(Code.call);
  			Code.put2(offset);
  			Code.load(cand);
  			Code.put(Code.add);
  			Code.store(cand);

  			Code.load(j);
  		    Code.loadConst(1);
  		    Code.put(Code.add);
  			Code.store(j); 

  		    Code.putJump(loopStart);

  			Code.fixup(jumpOutAdr);
			Code.load(cand);
		}
	}

}
