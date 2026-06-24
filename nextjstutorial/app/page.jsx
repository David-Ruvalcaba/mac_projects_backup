import LikeButton from "./like-button";

function Header({title}){
    return <h1>{`This is done with: ${title ? title:'Default Title'}`}</h1>;
}

export default function HomePage(){
    const names = ['David', 'John', 'Jane'];
    

    return (
        <div>
            {/* This is how you write comments */}
            <Header title="React" />
            <Header />
            <ul>
                {names.map((name,index)=>(
                    <li key={index}>{name}</li>
                ))}
            </ul>
            <LikeButton />
        </div>
    );
}

