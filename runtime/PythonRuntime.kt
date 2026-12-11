package py2kt.runtime
import java.math.BigInteger
import java.math.BigDecimal
import java.math.MathContext
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.concurrent.locks.ReentrantLock
import kotlin.math.*
import kotlin.random.Random

// Valores JVM e operações de compatibilidade, sem interpretador Python.
object Missing
private val Z=BigInteger.ZERO
private val O=BigInteger.ONE
fun intLiteral(s:String)=s.toBigInteger()
fun floatLiteral(s:String)=s.toDouble()
private fun bi(i:Int)=BigInteger.valueOf(i.toLong())
data class Complex(val real:Double,val imag:Double)
data class PyTuple(val items:List<Any?>)
data class Module(val name:String)
data class Marker(val name:String)
data class TypeValue(val name:String)
class PyError(val pyType:String,message:String,val klass:PyClass?=null):RuntimeException(message)
fun err(t:String,m:String):Nothing=throw PyError(t,m)
fun asError(v:Any?):PyError=v as? PyError?:err("TypeError","not an exception")
class Frame(val parent:Frame?=null,val locals:Set<String> = emptySet(),val globals:Set<String> = emptySet(),val nonlocals:Set<String> = emptySet()) {
    val values=linkedMapOf<String,Any?>()
    private fun root():Frame=parent?.root()?:this
    private fun outer(n:String):Frame { var p=parent;while(p!=null&&p.parent!=null){if(n in p.locals||p.values.containsKey(n))return p;p=p.parent};err("NameError","no nonlocal binding: $n") }
    fun get(n:String):Any? {if(n in globals&&parent!=null)return root().get(n);if(n in nonlocals)return outer(n).get(n);if(values.containsKey(n))return values[n];if(n in locals)err("UnboundLocalError",n);if(parent!=null)return parent.get(n);if(builtins.containsKey(n))return builtins[n];err("NameError",n)}
    fun set(n:String,v:Any?){when{n in globals&&parent!=null->root().values[n]=v;n in nonlocals->outer(n).values[n]=v;else->values[n]=v}}
}
data class Param(val name:String,val mode:String,val default:Any?=Missing)
class Native(val body:(List<Any?>,Map<String,Any?>)->Any?)
class PyFn(val name:String,val params:List<Param>,val closure:Frame,val locals:Set<String>,val globals:Set<String>,val nonlocals:Set<String>,val async:Boolean,val body:(Frame)->Any?){
    fun invoke(args:List<Any?>,kw:Map<String,Any?>):Any?{
        val f=Frame(closure,locals+params.map{it.name},globals,nonlocals);val left=LinkedHashMap(kw);var i=0
        for(p in params){val v:Any?=when(p.mode){"*"->PyTuple(args.drop(i)).also{i=args.size};"**"->linkedMapOf<Any?,Any?>().also{it.putAll(left);left.clear()};else->when{i<args.size->{if(left.containsKey(p.name))err("TypeError","duplicate ${p.name}");args[i++]};left.containsKey(p.name)->left.remove(p.name);p.default!==Missing->p.default;else->err("TypeError","missing ${p.name}")}};f.set(p.name,v)}
        if(i<args.size||left.isNotEmpty())err("TypeError","unexpected arguments: $name")
        return if(async)PyTask{body(f)} else body(f)
    }
}
class PyClass(val name:String,val bases:List<Any?>,val members:MutableMap<String,Any?>,val fields:List<String>,val props:Set<String>,val dataclass:Boolean){
    fun lookup(n:String):Any?{if(members.containsKey(n))return members[n];for(b in bases.filterIsInstance<PyClass>()){val v=b.lookup(n);if(v!==Missing)return v};return Missing}
    fun property(n:String):Boolean=n in props||bases.filterIsInstance<PyClass>().any{it.property(n)}
    fun extendsError():Boolean=bases.any{it is Marker&&it.name=="Exception"||it is PyClass&&it.extendsError()}
    fun isSubclassOf(other:PyClass):Boolean=this===other||bases.filterIsInstance<PyClass>().any{it.isSubclassOf(other)}
    fun instantiate(a:List<Any?>,k:Map<String,Any?>):Any?{if(extendsError())return PyError(name,a.firstOrNull()?.let(::pyStr)?:"",this);val o=PyObject(this);if(dataclass){if(a.size>fields.size||k.keys.any{it !in fields})err("TypeError","invalid arguments");fields.forEachIndexed{i,n->o.fields[n]=when{i<a.size->a[i];k.containsKey(n)->k[n];members.containsKey(n)->members[n];else->err("TypeError","missing $n")}}}else{val init=lookup("__init__");if(init!==Missing)call(init,listOf(o)+a,k)else if(a.isNotEmpty()||k.isNotEmpty())err("TypeError","unexpected constructor arguments")};return o}
}
class PyObject(val klass:PyClass){val fields=linkedMapOf<String,Any?>()}
fun makeClass(n:String,b:List<Any?>,m:MutableMap<String,Any?>,f:List<String>,p:Set<String>,d:Boolean):PyClass{val c=PyClass(n,b,m,f,p,d);if(b.any{it is Marker&&it.name=="Enum"})for((k,v) in m.toMap())if(v !is PyFn)m[k]=PyObject(c).also{it.fields["name"]=k;it.fields["value"]=v};return c}
fun matchesError(e:PyError,t:Any?):Boolean=when(t){is Marker->t.name=="Exception"||t.name==e.pyType;is PyClass->e.klass?.isSubclassOf(t)==true;else->false}
fun call(f:Any?,a:List<Any?> = emptyList(),k:Map<String,Any?> = emptyMap()):Any?=when(f){is PyFn->f.invoke(a,k);is Native->f.body(a,k);is PyClass->f.instantiate(a,k);is Marker->if(f.name.endsWith("Error")||f.name=="Exception")PyError(f.name,a.firstOrNull()?.let(::pyStr)?:"")else err("TypeError","not callable");else->err("TypeError","not callable: ${pyStr(f)}")}
fun pyList(x:List<Any?>)=x.toMutableList()
fun pyTuple(x:List<Any?>)=PyTuple(x)
fun pySet(x:List<Any?>)=x.toCollection(linkedSetOf())
fun pyDict(x:List<Pair<Any?,Any?>>)=linkedMapOf<Any?,Any?>().also{it.putAll(x)}
fun truth(v:Any?):Boolean=when(v){null->false;is Boolean->v;is BigInteger->v!=Z;is BigDecimal->v.signum()!=0;is Number->v.toDouble()!=0.0;is String->v.isNotEmpty();is Collection<*>->v.isNotEmpty();is Map<*,*>->v.isNotEmpty();is PyTuple->v.items.isNotEmpty();is Complex->v.real!=0.0||v.imag!=0.0;else->true}
fun pyAnd(a:Any?,b:()->Any?):Any?=if(truth(a))b()else a
fun pyOr(a:Any?,b:()->Any?):Any?=if(truth(a))a else b()
fun iterable(v:Any?):Iterable<Any?> = when(v){is PyTuple->v.items;is Map<*,*>->v.keys;is Iterable<*>->v;is String->v.map{it.toString()};else->err("TypeError","not iterable")}
fun unpack(v:Any?,n:Int)=iterable(v).toList().also{if(it.size!=n)err("ValueError","wrong number of values")}
private fun num(v:Any?):Number=when(v){is Number->v;is Boolean->if(v)O else Z;else->err("TypeError","not numeric: ${pyStr(v)}")}
private fun big(v:Any?):BigInteger=when(val n=num(v)){is BigInteger->n;is BigDecimal->n.toBigInteger();else->BigDecimal.valueOf(n.toDouble()).toBigInteger()}
private fun dec(v:Any?):BigDecimal=when(val n=num(v)){is BigDecimal->n;is BigInteger->n.toBigDecimal();else->BigDecimal.valueOf(n.toDouble())}
private fun isInt(v:Any?)=v is BigInteger||v is Boolean
private fun cx(v:Any?)=if(v is Complex)v else Complex(num(v).toDouble(),0.0)
fun bin(op:String,a:Any?,b:Any?):Any?{
    if(op=="+"&&a is String&&b is String)return a+b
    if(op=="+"&&a is List<*>&&b is List<*>)return (a+b).toMutableList()
    if(op=="+"&&a is PyTuple&&b is PyTuple)return PyTuple(a.items+b.items)
    if(op=="*"&&a is String&&isInt(b))return a.repeat(big(b).toInt().coerceAtLeast(0))
    if(op=="*"&&b is String&&isInt(a))return b.repeat(big(a).toInt().coerceAtLeast(0))
    if(a is Complex||b is Complex){val x=cx(a);val y=cx(b);return when(op){"+"->Complex(x.real+y.real,x.imag+y.imag);"-"->Complex(x.real-y.real,x.imag-y.imag);"*"->Complex(x.real*y.real-x.imag*y.imag,x.real*y.imag+x.imag*y.real);else->err("TypeError","complex operator")}}
    if(op in setOf("&","|","^","<<",">>")){val x=big(a);val y=big(b);return when(op){"&"->x.and(y);"|"->x.or(y);"^"->x.xor(y);"<<"->x.shiftLeft(y.toInt());else->x.shiftRight(y.toInt())}}
    if(a is BigDecimal||b is BigDecimal){val x=dec(a);val y=dec(b);return when(op){"+"->x+y;"-"->x-y;"*"->x*y;"/"->x.divide(y,MathContext(28));else->err("TypeError","decimal operator")}}
    if(op=="/"){val y=num(b).toDouble();if(y==0.0)err("ZeroDivisionError","division by zero");return num(a).toDouble()/y}
    if(isInt(a)&&isInt(b)){val x=big(a);val y=big(b);if(op in setOf("//","%")&&y==Z)err("ZeroDivisionError","division by zero");return when(op){"+"->x+y;"-"->x-y;"*"->x*y;"//"->{val(q,r)=x.divideAndRemainder(y);if(r!=Z&&x.signum()!=y.signum())q-O else q};"%"->{val r=x.remainder(y);if(r!=Z&&r.signum()!=y.signum())r+y else r};"**"->if(y.signum()<0)x.toDouble().pow(y.toDouble())else x.pow(y.intValueExact());else->err("TypeError","operator $op")}}
    val x=num(a).toDouble();val y=num(b).toDouble();if(op in setOf("//","%")&&y==0.0)err("ZeroDivisionError","division by zero");return when(op){"+"->x+y;"-"->x-y;"*"->x*y;"//"->floor(x/y);"%"->x-floor(x/y)*y;"**"->x.pow(y);else->err("TypeError","operator $op")}
}
fun unary(op:String,v:Any?):Any?=when(op){"not"->!truth(v);"+"->num(v);"-"->bin("-",Z,v);"~"->big(v).not();else->err("TypeError",op)}
fun equal(a:Any?,b:Any?):Boolean=if((a is Number||a is Boolean)&&(b is Number||b is Boolean)){if(isInt(a)&&isInt(b))big(a)==big(b)else if(a is BigDecimal||b is BigDecimal)dec(a).compareTo(dec(b))==0 else num(a).toDouble()==num(b).toDouble()}else a==b
private fun compare(a:Any?,b:Any?):Int=if(a is String&&b is String)a.compareTo(b)else if(isInt(a)&&isInt(b))big(a).compareTo(big(b))else if(a is BigDecimal||b is BigDecimal)dec(a).compareTo(dec(b))else num(a).toDouble().compareTo(num(b).toDouble())
fun compareChain(initial:Any?,parts:List<Pair<String,()->Any?>>):Boolean{var a=initial;for((op,thunk) in parts){val b=thunk();val r=when(op){"=="->equal(a,b);"!="->!equal(a,b);"<"->compare(a,b)<0;">"->compare(a,b)>0;"<="->compare(a,b)<=0;">="->compare(a,b)>=0;"is"->a===b;"is not"->a!==b;"in","not in"->{val c=if(b is String&&a is String)b.contains(a)else iterable(b).any{equal(it,a)};if(op=="in")c else !c};else->false};if(!r)return false;a=b};return true}
private fun pos(i:Any?,n:Int):Int{val raw=big(i).toInt();val p=if(raw<0)n+raw else raw;if(p !in 0 until n)err("IndexError","index out of range");return p}
fun index(o:Any?,i:Any?):Any?=when(o){is Map<*,*>->if(o.containsKey(i))o[i]else err("KeyError",pyRepr(i));is List<*>->o[pos(i,o.size)];is PyTuple->o.items[pos(i,o.items.size)];is String->o[pos(i,o.length)].toString();else->err("TypeError","not subscriptable")}
@Suppress("UNCHECKED_CAST")
fun setIndex(o:Any?,i:Any?,v:Any?){when(o){is MutableMap<*,*>->(o as MutableMap<Any?,Any?>)[i]=v;is MutableList<*>->(o as MutableList<Any?>)[pos(i,o.size)]=v;else->err("TypeError","not mutable")}}
fun setAttr(o:Any?,n:String,v:Any?){if(o is PyObject)o.fields[n]=v else err("AttributeError",n)}
fun concat(xs:List<Any?>)=xs.joinToString(""){pyStr(it)}
private fun ds(x:Double)=when{x.isNaN()->"nan";x==Double.POSITIVE_INFINITY->"inf";x==Double.NEGATIVE_INFINITY->"-inf";else->x.toString().replace('E','e')}
private fun cp(x:Double)=if(x==floor(x)&&x.isFinite())x.toLong().toString()else ds(x)
fun pyRepr(v:Any?):String=if(v is String){val q=if(v.contains('\'')&&!v.contains('"'))'"' else '\'';"$q"+v.replace("\\","\\\\").replace(q.toString(),"\\$q").replace("\n","\\n").replace("\t","\\t")+q}else pyStr(v)
fun pyStr(v:Any?):String=when(v){null->"None";is Boolean->if(v)"True" else "False";is String->v;is BigDecimal->v.toPlainString();is Double->ds(v);is Complex->if(v.real==0.0)cp(v.imag)+"j" else "("+cp(v.real)+(if(v.imag>=0)"+" else "")+cp(v.imag)+"j)";is PyTuple->v.items.joinToString(", ","(",if(v.items.size==1)",)" else ")"){pyRepr(it)};is List<*>->v.joinToString(", ","[","]"){pyRepr(it)};is Set<*>->if(v.isEmpty())"set()" else v.joinToString(", ","{","}"){pyRepr(it)};is Map<*,*>->v.entries.joinToString(", ","{","}"){pyRepr(it.key)+": "+pyRepr(it.value)};is TypeValue->"<class '${v.name}'>";is PyError->v.message?:"";is PyClass->"<class '${v.name}'>";is PyObject->"<${v.klass.name} object>";else->v.toString()}
fun formatValue(v:Any?,fmt:String):String{if(fmt.isEmpty())return pyStr(v);if(Regex("\\.\\d+f").matches(fmt))return String.format(Locale.US,"%$fmt",num(v).toDouble());err("ValueError","unsupported format: $fmt")}
@Suppress("UNCHECKED_CAST")
fun attr(o:Any?,n:String):Any?{
    if(o is PyObject){if(o.fields.containsKey(n))return o.fields[n];val v=o.klass.lookup(n);if(v!==Missing)return if(v is PyFn){if(o.klass.property(n))call(v,listOf(o))else Native{a,k->call(v,listOf(o)+a,k)}}else v}
    if(o is PyClass){val v=o.lookup(n);if(v!==Missing)return v}
    if(o is Module)return importName(o.name,n)
    if(o is Complex)return when(n){"real"->o.real;"imag"->o.imag;else->err("AttributeError",n)}
    if(o is MutableList<*>){val l=o as MutableList<Any?>;if(n=="append")return Native{a,_->l.add(a[0]);null};if(n=="extend")return Native{a,_->l.addAll(iterable(a[0]));null}}
    if(o is Map<*,*>){if(n=="get")return Native{a,_->if(o.containsKey(a[0]))o[a[0]]else a.getOrNull(1)};if(n=="items")return Native{_,_->o.entries.map{PyTuple(listOf(it.key,it.value))}}}
    if(o is Set<*>&&n=="issubset")return Native{a,_->o.all{v->iterable(a[0]).any{equal(v,it)}}}
    if(o is String&&n=="endswith")return Native{a,_->o.endsWith(a[0] as String)}
    if(o is Thread){if(n=="start")return Native{_,_->o.start();null};if(n=="join")return Native{_,_->o.join();null}}
    err("AttributeError",n)
}
fun asLock(v:Any?):ReentrantLock=v as? ReentrantLock?:err("TypeError","only lock contexts supported")
class PyTask(val action:()->Any?)
fun awaitValue(v:Any?):Any?=if(v is PyTask)v.action()else err("TypeError","not awaitable")
private fun typeName(v:Any?):String=when(v){null->"NoneType";is String->"str";is Boolean->"bool";is BigInteger->"int";is BigDecimal->"decimal.Decimal";is Number->"float";is Complex->"complex";is PyTuple->"tuple";is List<*>->"list";is Set<*>->"set";is Map<*,*>->"dict";is PyObject->v.klass.name;else->"object"}
private fun builtin(n:String,f:(List<Any?>,Map<String,Any?>)->Any?)=n to Native(f)
private val builtins:Map<String,Any?> = linkedMapOf(
    builtin("print"){a,k->print(a.joinToString(k["sep"]?.let(::pyStr)?:" "){pyStr(it)}+(k["end"]?.let(::pyStr)?:"\n"));null},
    builtin("input"){a,_->if(a.isNotEmpty())print(pyStr(a[0]));System.out.flush();readLine()?:err("EOFError","EOF when reading a line")},
    builtin("int"){a,_->val v=a.firstOrNull()?:Z;try{if(v is String)v.trim().toBigInteger()else big(v)}catch(e:NumberFormatException){err("ValueError","invalid int")}},
    builtin("float"){a,_->val v=a.firstOrNull()?:Z;try{if(v is String)v.trim().toDouble()else num(v).toDouble()}catch(e:NumberFormatException){err("ValueError","invalid float")}},
    builtin("str"){a,_->if(a.isEmpty())"" else pyStr(a[0])},builtin("bool"){a,_->truth(a.firstOrNull())},
    builtin("len"){a,_->bi(if(a[0] is String)(a[0] as String).length else iterable(a[0]).count())},
    builtin("sum"){a,_->iterable(a[0]).fold(a.getOrElse(1){Z}){acc,v->bin("+",acc,v)}},
    builtin("range"){a,_->val start=if(a.size==1)Z else big(a[0]);val stop=big(a[if(a.size==1)0 else 1]);val step=if(a.size>2)big(a[2])else O;if(step==Z)err("ValueError","zero step");generateSequence(start){it+step}.takeWhile{if(step.signum()>0)it<stop else it>stop}.asIterable()},
    builtin("list"){a,_->if(a.isEmpty())mutableListOf<Any?>()else iterable(a[0]).toMutableList()},builtin("set"){a,_->if(a.isEmpty())linkedSetOf<Any?>()else iterable(a[0]).toCollection(linkedSetOf())},
    builtin("map"){a,_->iterable(a[1]).map{call(a[0],listOf(it))}},builtin("filter"){a,_->iterable(a[1]).filter{truth(call(a[0],listOf(it)))}},
    builtin("type"){a,_->TypeValue(typeName(a[0]))},builtin("isinstance"){a,_->val v=a[0];val t=a[1];when(t){is PyClass->v is PyObject&&v.klass.isSubclassOf(t);is Marker->typeName(v)==t.name;else->false}},
    "dict" to Marker("dict"),"Exception" to Marker("Exception"),"ValueError" to Marker("ValueError"),"TypeError" to Marker("TypeError"),"ZeroDivisionError" to Marker("ZeroDivisionError")
)
fun importName(m:String,n:String):Any?=when("$m.$n"){
    "functools.reduce"->Native{a,_->val xs=iterable(a[1]).toList();if(a.size>2)xs.fold(a[2]){acc,v->call(a[0],listOf(acc,v))}else{if(xs.isEmpty())err("TypeError","empty reduce");xs.drop(1).fold(xs[0]){acc,v->call(a[0],listOf(acc,v))}}}
    "abc.ABC","abc.abstractmethod","dataclasses.dataclass","enum.Enum"->Marker(n)
    "decimal.Decimal"->Native{a,_->try{BigDecimal(pyStr(a[0]))}catch(e:NumberFormatException){err("ValueError","invalid decimal")}}
    "re.fullmatch"->Native{a,_->Regex(a[0] as String).matchEntire(a[1] as String)}
    "threading.Lock"->Native{_,_->ReentrantLock()}
    "threading.Thread"->Native{a,k->val target=k["target"]?:a.firstOrNull();val args=k["args"]?.let{iterable(it).toList()}?:emptyList();Thread{call(target,args)}}
    "time.sleep"->Native{a,_->Thread.sleep((num(a[0]).toDouble()*1000).toLong());null}
    "time.perf_counter"->Native{_,_->System.nanoTime()/1e9}
    "random.uniform"->Native{a,_->val x=num(a[0]).toDouble();val y=num(a[1]).toDouble();x+(y-x)*Random.nextDouble()}
    "asyncio.sleep"->Native{a,_->PyTask{Thread.sleep((num(a[0]).toDouble()*1000).toLong());null}}
    "asyncio.run"->Native{a,_->awaitValue(a[0])}
    "asyncio.gather"->Native{a,_->PyTask{val pool=java.util.concurrent.Executors.newFixedThreadPool(a.size.coerceAtLeast(1));try{val tasks=a.map{v->CompletableFuture.supplyAsync({awaitValue(v)},pool)};tasks.map{it.get()}}finally{pool.shutdown()}}}
    else->err("ImportError","unsupported import: $m.$n")
}
