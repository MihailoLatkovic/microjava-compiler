
package rs.ac.bg.etf.pp1;

import java_cup.runtime.Symbol;

%%

%{
    // Ukljucivanje informacije o poziciji tokena
    private Symbol new_symbol(int type) {
        return new Symbol(type, yyline + 1, yycolumn);
    }

    private Symbol new_symbol(int type, Object value) {
        return new Symbol(type, yyline + 1, yycolumn, value);
    }

    // Privremene promenljive za akumulaciju grešaka
    private StringBuilder errorBuffer = new StringBuilder();
    private int errorLine = -1;
    private int errorColumn = -1;

    private void flushErrors() {
        if (errorBuffer.length() > 0) {
            System.err.println("Leksicka greska  (" + errorBuffer.toString() + ") u liniji " + errorLine + " i koloni " + errorColumn);
            errorBuffer.setLength(0); // Resetovanje akumuliranih grešaka
        }
    }
    private void dodaj(Object s) {
        if (errorBuffer.length() == 0) {
            errorLine = yyline + 1;
            errorColumn = yycolumn + 1;
        }
        errorBuffer.append(s);
    }
%}

%cup
%line
%column

%xstate COMMENT

%eofval{
    flushErrors(); // Ispis preostalih grešaka na kraju fajla
    return new_symbol(sym.EOF);
%eofval}

%%

" " 	{flushErrors(); }
"\b" 	{flushErrors(); }
"\t" 	{flushErrors(); }
"\r\n" 	{flushErrors(); }
"\f" 	{flushErrors(); }

"program"   { flushErrors(); return new_symbol(sym.PROG, yytext()); }
"print"     { flushErrors(); return new_symbol(sym.PRINT, yytext()); }
"return"    { flushErrors(); return new_symbol(sym.RETURN, yytext()); }
"const"     { flushErrors(); return new_symbol(sym.CONST, yytext()); }
"+"         { flushErrors(); return new_symbol(sym.PLUS, yytext()); }
"="         { flushErrors(); return new_symbol(sym.EQUAL, yytext()); }
";"         { flushErrors(); return new_symbol(sym.SEMI, yytext()); }
","         { flushErrors(); return new_symbol(sym.COMMA, yytext()); }
"("         { flushErrors(); return new_symbol(sym.LPAREN, yytext()); }
")"         { flushErrors(); return new_symbol(sym.RPAREN, yytext()); }
"{"         { flushErrors(); return new_symbol(sym.LBRACE, yytext()); }
"}"         { flushErrors(); return new_symbol(sym.RBRACE, yytext()); }
"["         { flushErrors(); return new_symbol(sym.LBRACKET, yytext()); }
"]"         { flushErrors(); return new_symbol(sym.RBRACKET, yytext()); }
"*"         { flushErrors(); return new_symbol(sym.MUL, yytext()); }
"/"         { flushErrors(); return new_symbol(sym.DIV, yytext()); }
"-"         { flushErrors(); return new_symbol(sym.MINUS, yytext()); }
"%"         { flushErrors(); return new_symbol(sym.MOD, yytext()); }
"'"         { flushErrors(); return new_symbol(sym.APOS, yytext()); }
"++"        { flushErrors(); return new_symbol(sym.INC, yytext()); }
"--"        { flushErrors(); return new_symbol(sym.DEC, yytext()); }
"=="        { flushErrors(); return new_symbol(sym.EQ, yytext()); }
"!="        { flushErrors(); return new_symbol(sym.NOEQ, yytext()); }
"<"         { flushErrors(); return new_symbol(sym.LESS, yytext()); }
">"         { flushErrors(); return new_symbol(sym.GREATER, yytext()); }
"<="        { flushErrors(); return new_symbol(sym.LESSEQ, yytext()); }
">="        { flushErrors(); return new_symbol(sym.GREATEREQ, yytext()); }
"||"        { flushErrors(); return new_symbol(sym.OR, yytext()); }
"&&"        { flushErrors(); return new_symbol(sym.AND, yytext()); }
"."         { flushErrors(); return new_symbol(sym.DOT, yytext()); }
"read"      { flushErrors(); return new_symbol(sym.READ, yytext()); }
"new"       { flushErrors(); return new_symbol(sym.NEW, yytext()); }
"union"     { flushErrors(); return new_symbol(sym.UNION, yytext()); }
"if"        { flushErrors(); return new_symbol(sym.IF, yytext()); }
"else"      { flushErrors(); return new_symbol(sym.ELSE, yytext()); }
"do"        { flushErrors(); return new_symbol(sym.DO, yytext()); }
"while"     { flushErrors(); return new_symbol(sym.WHILE, yytext()); }
"break"     { flushErrors(); return new_symbol(sym.BREAK, yytext()); }
"continue"  { flushErrors(); return new_symbol(sym.CONTINUE, yytext()); }
"map"       { flushErrors(); return new_symbol(sym.MAP, yytext()); }
"add"       { flushErrors(); return new_symbol(sym.ADD, yytext()); }
"addAll"    { flushErrors(); return new_symbol(sym.ADDALL, yytext()); }
"true"      { flushErrors(); return new_symbol(sym.BOOL, yytext()); }
"false"     { flushErrors(); return new_symbol(sym.BOOL, yytext()); }
"ord"       { flushErrors(); return new_symbol(sym.ORD, yytext()); }

"//" { yybegin(COMMENT); flushErrors(); }
<COMMENT> . { /* Ostajemo u komentaru */ }
<COMMENT> "\r\n" { flushErrors(); yybegin(YYINITIAL); }

[0-9]+  { flushErrors(); return new_symbol(sym.NUMBER, new Integer(yytext())); }
([a-z]|[A-Z])[a-z|A-Z|0-9|_]* { flushErrors(); return new_symbol(sym.IDENT, yytext()); }
"'"([A-Z]|[a-z])"'" { flushErrors(); return new_symbol(sym.CHAR, yytext()); }

. { dodaj(yytext()); }









