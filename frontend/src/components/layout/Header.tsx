import "./Header.css";

interface HeaderProps{
    title: string;
    subtitle?: string;
}

const Header = ({title, subtitle}: HeaderProps)=> {
    return(
        <div  className="page-header">
            <h1>{title}</h1>
            {subtitle && <p>{subtitle}</p>}
        </div>
    );
};

export default Header;